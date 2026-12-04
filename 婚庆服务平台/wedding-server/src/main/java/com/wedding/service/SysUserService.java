package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.dto.ChangePasswordDTO;
import com.wedding.dto.ForgetPasswordDTO;
import com.wedding.dto.LoginDTO;
import com.wedding.dto.RegisterDTO;
import com.wedding.dto.UpdateProfileDTO;
import com.wedding.entity.SysUser;

import java.util.List;

/**
 * 前台用户服务
 */
public interface SysUserService extends IService<SysUser> {

    /** 注册(密码BCrypt加密) */
    void register(RegisterDTO dto);

    /** 登录,返回token */
    String login(LoginDTO dto);

    /** 获取用户名对应的密保问题列表(找回密码步骤1) */
    List<String> getSecurityQuestions(String username);

    /** 找回密码(密保答案验证通过后重置) */
    void forgetPassword(ForgetPasswordDTO dto);

    /** 修改密码 */
    void changePassword(Long userId, ChangePasswordDTO dto);

    /** 修改资料 */
    void updateProfile(Long userId, UpdateProfileDTO dto);
}
