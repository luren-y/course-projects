package com.wedding.controller.admin;

import com.wedding.common.BusinessException;
import com.wedding.common.Result;
import com.wedding.entity.SysBanner;
import com.wedding.service.SysBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 后台-轮播图管理
 */
@Api(tags = "后台-轮播图管理")
@RestController
@RequestMapping("/api/admin/banner")
public class AdminBannerController {

    @Autowired
    private SysBannerService bannerService;

    @ApiOperation("轮播图列表")
    @GetMapping("/list")
    public Result<List<SysBanner>> list() {
        return Result.ok(bannerService.list());
    }

    @ApiOperation("新增轮播图")
    @PostMapping
    public Result<Void> save(@RequestBody SysBanner banner) {
        if (banner.getImageUrl() == null || banner.getImageUrl().isBlank()) {
            throw new BusinessException("轮播图片URL不能为空");
        }
        banner.setId(null);
        bannerService.save(banner);
        return Result.ok();
    }

    @ApiOperation("编辑轮播图")
    @PutMapping
    public Result<Void> update(@RequestBody SysBanner banner) {
        if (banner.getId() == null) {
            throw new BusinessException("轮播图ID不能为空");
        }
        bannerService.updateById(banner);
        return Result.ok();
    }

    @ApiOperation("删除轮播图(软删除)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.removeById(id);
        return Result.ok();
    }

    @ApiOperation("上下架")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        bannerService.changeStatus(id, status);
        return Result.ok();
    }
}
