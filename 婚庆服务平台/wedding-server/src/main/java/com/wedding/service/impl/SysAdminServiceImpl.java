package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.dto.LoginDTO;
import com.wedding.entity.SysAdmin;
import com.wedding.mapper.SysAdminMapper;
import com.wedding.service.SysAdminService;
import com.wedding.utils.PasswordUtils;
import com.wedding.utils.StpAdminUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 管理员服务实现(使用独立会话 loginType=admin,与前台用户隔离)
 */
@Service
public class SysAdminServiceImpl extends ServiceImpl<SysAdminMapper, SysAdmin> implements SysAdminService {

    @Override
    public String login(LoginDTO dto) {
        SysAdmin admin = getByUsername(dto.getUsername());
        if (admin == null || !PasswordUtils.matches(dto.getPassword(), admin.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        StpAdminUtil.login(admin.getId());
        admin.setLastLoginTime(LocalDateTime.now());
        updateById(admin);
        return StpAdminUtil.stpLogic.getTokenValue();
    }

    @Override
    public SysAdmin getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysAdmin>().eq(SysAdmin::getUsername, username));
    }
}
