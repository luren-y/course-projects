package com.wedding.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wedding.common.BusinessException;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.SysUser;
import com.wedding.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台-用户管理
 */
@Api(tags = "后台-用户管理")
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private SysUserService userService;

    @ApiOperation("用户列表(分页)")
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            qw.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword);
        }
        qw.orderByDesc(SysUser::getCreateTime);
        return Result.ok(PageResult.of(userService.page(new Page<>(page, size), qw)));
    }

    @ApiOperation("启用/禁用用户")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser user = userService.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userService.updateById(user);
        return Result.ok();
    }
}
