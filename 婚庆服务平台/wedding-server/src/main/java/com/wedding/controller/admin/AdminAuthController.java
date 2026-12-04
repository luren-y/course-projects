package com.wedding.controller.admin;

import com.wedding.common.Result;
import com.wedding.dto.LoginDTO;
import com.wedding.entity.SysAdmin;
import com.wedding.service.SysAdminService;
import com.wedding.utils.StpAdminUtil;
import com.wedding.vo.AdminInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台-管理员认证
 */
@Api(tags = "后台-管理员认证")
@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    @Autowired
    private SysAdminService adminService;

    @ApiOperation("管理员登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginDTO dto) {
        String token = adminService.login(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        return Result.ok(data);
    }

    @ApiOperation("退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpAdminUtil.logout();
        return Result.ok();
    }

    @ApiOperation("当前管理员信息")
    @GetMapping("/info")
    public Result<AdminInfoVO> info() {
        SysAdmin admin = adminService.getById(StpAdminUtil.getLoginIdAsLong());
        AdminInfoVO vo = new AdminInfoVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setNickname(admin.getNickname());
        vo.setRole(admin.getRole());
        return Result.ok(vo);
    }
}
