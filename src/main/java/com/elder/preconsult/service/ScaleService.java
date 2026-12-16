package com.elder.preconsult.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elder.preconsult.common.BusinessException;
import com.elder.preconsult.common.ErrorCode;
import com.elder.preconsult.entity.Scale;
import com.elder.preconsult.mapper.ScaleMapper;
import com.elder.preconsult.vo.ScaleStatsVO;
import com.elder.preconsult.vo.ScaleVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 量表业务层。只返回 VO，不向调用方泄漏 entity。
 */
@Service
public class ScaleService {

    private final ScaleMapper scaleMapper;

    public ScaleService(ScaleMapper scaleMapper) {
        this.scaleMapper = scaleMapper;
    }

    /**
     * 查询启用状态的量表列表，按 id 升序。空列表属于正常业务结果，不抛异常。
     *
     * @param category    可选分类；为 null 或空白时不加筛选条件，行为与原来一致
     * @param scoringType 可选计分方式，大小写不敏感；为 null 或空白时不加该条件
     * @param minItems    可选最少题目数；非数字或负数抛业务异常（错误码 40000）
     */
    public List<ScaleVO> listEnabled(String category, String scoringType, String minItems) {
        LambdaQueryWrapper<Scale> wrapper = new LambdaQueryWrapper<Scale>()
                .eq(Scale::getStatus, 1);
        if (category != null && !category.isBlank()) {
            wrapper.eq(Scale::getCategory, category.trim());
        }
        if (scoringType != null && !scoringType.isBlank()) {
            wrapper.eq(Scale::getScoringType, scoringType.trim().toUpperCase());
        }
        if (minItems != null && !minItems.isBlank()) {
            int threshold = parseMinItems(minItems);
            wrapper.ge(Scale::getItemCount, threshold);
        }
        wrapper.orderByAsc(Scale::getId);
        List<Scale> scales = scaleMapper.selectList(wrapper);
        return scales.stream().map(this::toVO).toList();
    }

    /** 解析最少题目数参数，非数字或负数抛业务异常（错误码 40000） */
    private int parseMinItems(String raw) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 0) {
                throw new BusinessException(ErrorCode.PARAM_INVALID, "minItems 不能为负数：" + raw);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "minItems 必须是整数：" + raw);
        }
    }

    /**
     * 按编码查询量表，不存在时抛业务异常（错误码 40001）。
     */
    public ScaleVO getByCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "量表编码不能为空");
        }
        Scale scale = scaleMapper.selectOne(
                new LambdaQueryWrapper<Scale>()
                        .eq(Scale::getCode, code.trim().toUpperCase()));
        if (scale == null) {
            throw new BusinessException(ErrorCode.SCALE_NOT_FOUND, "量表不存在：" + code);
        }
        return toVO(scale);
    }

    /**
     * 统计启用量表的总数、分类数、题目总数及各分类数量。
     * 全部数据从数据库实时聚合，不硬编码任何数字（AGENT.md B-4）。
     * 无数据时返回全 0 与空 Map，属正常业务结果，不抛异常。
     */
    public ScaleStatsVO stats() {
        List<Scale> scales = scaleMapper.selectList(
                new LambdaQueryWrapper<Scale>().eq(Scale::getStatus, 1));
        int totalScales = scales.size();
        int totalItems = scales.stream()
                .mapToInt(s -> s.getItemCount() == null ? 0 : s.getItemCount())
                .sum();
        Map<String, Long> categoryCount = scales.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getCategory() == null ? "未分类" : s.getCategory(),
                        Collectors.counting()));
        return new ScaleStatsVO(totalScales, categoryCount.size(), totalItems, categoryCount);
    }

    private ScaleVO toVO(Scale scale) {
        return new ScaleVO(
                scale.getCode(),
                scale.getName(),
                scale.getCategory(),
                scale.getScoringType(),
                scale.getItemCount());
    }
}
