package com.wedding.controller.front;

import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.WeddingPackage;
import com.wedding.service.WeddingPackageService;
import com.wedding.service.WeddingReviewService;
import com.wedding.vo.ReviewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 前台-婚庆套餐模块(含公开评价查看)
 */
@Api(tags = "前台-婚庆套餐模块")
@RestController
@RequestMapping("/api/front/package")
public class FrontPackageController {

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private WeddingReviewService reviewService;

    @ApiOperation("套餐列表(分页+名称搜索)")
    @GetMapping("/list")
    public Result<PageResult<WeddingPackage>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(packageService.frontPage(page, size, keyword));
    }

    @ApiOperation("套餐详情(浏览量+1)")
    @GetMapping("/{id}")
    public Result<WeddingPackage> detail(@PathVariable Long id) {
        return Result.ok(packageService.frontDetail(id));
    }

    @ApiOperation("热门套餐Top6")
    @GetMapping("/hot")
    public Result<List<WeddingPackage>> hot() {
        return Result.ok(packageService.hotTop(6));
    }

    @ApiOperation("套餐评价列表(公开)")
    @GetMapping("/{id}/reviews")
    public Result<PageResult<ReviewVO>> reviews(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(reviewService.pageByPackage(id, page, size));
    }

    @ApiOperation("套餐评分统计(公开){avg,total}")
    @GetMapping("/{id}/review-stats")
    public Result<Map<String, Object>> reviewStats(@PathVariable Long id) {
        return Result.ok(reviewService.stats(id));
    }
}
