package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.dto.CollectDTO;
import com.wedding.service.WeddingCollectService;
import com.wedding.vo.CollectVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 前台-收藏模块
 */
@Api(tags = "前台-收藏模块")
@RestController
@RequestMapping("/api/front/collect")
public class FrontCollectController {

    @Autowired
    private WeddingCollectService collectService;

    @ApiOperation("收藏")
    @PostMapping
    public Result<Void> collect(@RequestBody @Valid CollectDTO dto) {
        collectService.collect(StpUtil.getLoginIdAsLong(), dto.getCollectType(), dto.getTargetId());
        return Result.ok();
    }

    @ApiOperation("取消收藏")
    @DeleteMapping
    public Result<Void> uncollect(@RequestBody @Valid CollectDTO dto) {
        collectService.uncollect(StpUtil.getLoginIdAsLong(), dto.getCollectType(), dto.getTargetId());
        return Result.ok();
    }

    @ApiOperation("我的收藏(按类型分组查看)")
    @GetMapping("/list")
    public Result<PageResult<CollectVO>> list(
            @RequestParam(required = false) Integer collectType,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(collectService.myCollects(StpUtil.getLoginIdAsLong(), collectType, page, size));
    }

    @ApiOperation("是否已收藏")
    @GetMapping("/check")
    public Result<Boolean> check(@RequestParam Integer collectType, @RequestParam Long targetId) {
        return Result.ok(collectService.isCollected(StpUtil.getLoginIdAsLong(), collectType, targetId));
    }
}
