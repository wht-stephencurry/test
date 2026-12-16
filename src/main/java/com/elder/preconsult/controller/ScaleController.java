package com.elder.preconsult.controller;

import com.elder.preconsult.common.ApiResponse;
import com.elder.preconsult.service.ScaleService;
import com.elder.preconsult.vo.ScaleStatsVO;
import com.elder.preconsult.vo.ScaleVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 量表接口。Controller 只做参数接收与响应包装，不写业务逻辑、不注入 Mapper。
 */
@RestController
@RequestMapping("/api/scales")
public class ScaleController {

    private final ScaleService scaleService;

    public ScaleController(ScaleService scaleService) {
        this.scaleService = scaleService;
    }

    /**
     * 查询启用状态的量表列表。
     *
     * @param category    可选分类；不传则返回全部，传空串等同不传
     * @param scoringType 可选计分方式，大小写不敏感；可与 category 叠加
     * @param minItems    可选最少题目数；用 String 接参以便手动校验，非法值抛业务异常 40000
     */
    @GetMapping
    public ApiResponse<List<ScaleVO>> list(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "scoringType", required = false) String scoringType,
            @RequestParam(value = "minItems", required = false) String minItems) {
        return ApiResponse.ok(scaleService.listEnabled(category, scoringType, minItems));
    }

    /**
     * 统计量表总数、分类数与题目总数。
     * 注意：该路径必须声明在 /{code} 之前，否则 stats 会被当成 code 匹配。
     */
    @GetMapping("/stats")
    public ApiResponse<ScaleStatsVO> stats() {
        return ApiResponse.ok(scaleService.stats());
    }

    /**
     * 按编码查询单个量表，code 不区分大小写。
     */
    @GetMapping("/{code}")
    public ApiResponse<ScaleVO> detail(@PathVariable("code") String code) {
        return ApiResponse.ok(scaleService.getByCode(code));
    }
}
