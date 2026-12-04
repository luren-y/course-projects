package com.wedding.controller.front;

import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.WeddingCase;
import com.wedding.service.WeddingCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 前台-婚礼案例模块
 */
@Api(tags = "前台-婚礼案例模块")
@RestController
@RequestMapping("/api/front/case")
public class FrontCaseController {

    @Autowired
    private WeddingCaseService caseService;

    @ApiOperation("案例列表(分页,仅已发布)")
    @GetMapping("/list")
    public Result<PageResult<WeddingCase>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size) {
        return Result.ok(caseService.frontPage(page, size));
    }

    @ApiOperation("案例详情")
    @GetMapping("/{id}")
    public Result<WeddingCase> detail(@PathVariable Long id) {
        return Result.ok(caseService.getById(id));
    }
}
