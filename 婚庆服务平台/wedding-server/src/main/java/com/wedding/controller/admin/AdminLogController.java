package com.wedding.controller.admin;

import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.SysLog;
import com.wedding.service.SysLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台-操作审计日志
 */
@Api(tags = "后台-操作审计日志")
@RestController
@RequestMapping("/api/admin/log")
public class AdminLogController {

    @Autowired
    private SysLogService logService;

    @ApiOperation("日志列表(分页,只读)")
    @GetMapping("/list")
    public Result<PageResult<SysLog>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(logService.pageList(page, size));
    }
}
