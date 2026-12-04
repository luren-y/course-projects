package com.wedding.controller.front;

import com.wedding.common.Result;
import com.wedding.entity.SysBanner;
import com.wedding.service.SysBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 前台-轮播图(首页)
 */
@Api(tags = "前台-轮播图")
@RestController
@RequestMapping("/api/front/banner")
public class FrontBannerController {

    @Autowired
    private SysBannerService bannerService;

    @ApiOperation("首页轮播图列表(仅上架,按sort排序)")
    @GetMapping("/list")
    public Result<List<SysBanner>> list() {
        return Result.ok(bannerService.frontList());
    }
}
