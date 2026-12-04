package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.wedding.common.Result;
import com.wedding.dto.ReviewDTO;
import com.wedding.service.WeddingReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 前台-套餐评价(发表/资格检查;评价列表见 FrontPackageController 公开接口)
 */
@Api(tags = "前台-套餐评价")
@RestController
@RequestMapping("/api/front/review")
public class FrontReviewController {

    @Autowired
    private WeddingReviewService reviewService;

    @ApiOperation("发表套餐评价(需已完成订单)")
    @PostMapping
    public Result<Void> submit(@RequestBody @Valid ReviewDTO dto) {
        reviewService.submit(StpUtil.getLoginIdAsLong(), dto.getPackageId(), dto.getRating(), dto.getContent());
        return Result.ok();
    }

    @ApiOperation("检查当前用户评价资格")
    @GetMapping("/check")
    public Result<Map<String, Object>> check(@RequestParam Long packageId) {
        return Result.ok(reviewService.check(StpUtil.getLoginIdAsLong(), packageId));
    }
}
