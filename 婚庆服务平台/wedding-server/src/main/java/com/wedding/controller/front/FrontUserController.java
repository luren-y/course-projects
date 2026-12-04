package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.wedding.common.Result;
import com.wedding.dto.ChangePasswordDTO;
import com.wedding.dto.ForgetPasswordDTO;
import com.wedding.dto.LoginDTO;
import com.wedding.dto.RegisterDTO;
import com.wedding.dto.UpdateProfileDTO;
import com.wedding.entity.SysUser;
import com.wedding.service.SysUserService;
import com.wedding.vo.UserInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台-用户模块
 */
@Api(tags = "前台-用户模块")
@RestController
@RequestMapping("/api/front/user")
public class FrontUserController {

    @Autowired
    private SysUserService userService;

    @ApiOperation("注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO dto) {
        userService.register(dto);
        return Result.ok();
    }

    @ApiOperation("登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Valid LoginDTO dto) {
        String token = userService.login(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        return Result.ok(data);
    }

    @ApiOperation("获取密保问题(找回密码步骤1)")
    @GetMapping("/forget/questions")
    public Result<List<String>> forgetQuestions(@RequestParam String username) {
        return Result.ok(userService.getSecurityQuestions(username));
    }

    @ApiOperation("找回密码(密保验证+重置)")
    @PostMapping("/forget")
    public Result<Void> forget(@RequestBody @Valid ForgetPasswordDTO dto) {
        userService.forgetPassword(dto);
        return Result.ok();
    }

    @ApiOperation("获取个人信息")
    @GetMapping("/info")
    public Result<UserInfoVO> info() {
        SysUser user = userService.getById(StpUtil.getLoginIdAsLong());
        return Result.ok(UserInfoVO.from(user));
    }

    @ApiOperation("修改密码")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordDTO dto) {
        userService.changePassword(StpUtil.getLoginIdAsLong(), dto);
        return Result.ok();
    }

    @ApiOperation("修改个人资料")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody @Valid UpdateProfileDTO dto) {
        userService.updateProfile(StpUtil.getLoginIdAsLong(), dto);
        return Result.ok();
    }
}
