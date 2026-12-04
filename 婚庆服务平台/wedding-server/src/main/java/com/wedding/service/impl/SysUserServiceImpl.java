package com.wedding.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.dto.ChangePasswordDTO;
import com.wedding.dto.ForgetPasswordDTO;
import com.wedding.dto.LoginDTO;
import com.wedding.dto.RegisterDTO;
import com.wedding.dto.UpdateProfileDTO;
import com.wedding.entity.SysUser;
import com.wedding.mapper.SysUserMapper;
import com.wedding.service.SysUserService;
import com.wedding.utils.PasswordUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 前台用户服务实现
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Override
    public void register(RegisterDTO dto) {
        long count = count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(PasswordUtils.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setSecurityQuestion(dto.getQuestion1() + "," + dto.getQuestion2());
        // 密保答案整体加密存储
        user.setSecurityAnswer(PasswordUtils.encode(dto.getAnswer1() + "," + dto.getAnswer2()));
        user.setStatus(Constants.STATUS_ENABLED);
        save(user);
    }

    @Override
    public String login(LoginDTO dto) {
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !PasswordUtils.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == Constants.STATUS_DISABLED) {
            throw new BusinessException("账号已被禁用,请联系管理员");
        }
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    @Override
    public List<String> getSecurityQuestions(String username) {
        if (StrUtil.isBlank(username)) {
            throw new BusinessException("用户名不能为空");
        }
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return Arrays.asList(user.getSecurityQuestion().split(","));
    }

    @Override
    public void forgetPassword(ForgetPasswordDTO dto) {
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtils.matches(dto.getAnswer1() + "," + dto.getAnswer2(), user.getSecurityAnswer())) {
            throw new BusinessException("密保答案错误");
        }
        user.setPassword(PasswordUtils.encode(dto.getNewPassword()));
        updateById(user);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!PasswordUtils.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(PasswordUtils.encode(dto.getNewPassword()));
        updateById(user);
        // 修改密码后强制重新登录
        StpUtil.logout(userId);
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileDTO dto) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (StrUtil.isNotBlank(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        updateById(user);
    }
}
