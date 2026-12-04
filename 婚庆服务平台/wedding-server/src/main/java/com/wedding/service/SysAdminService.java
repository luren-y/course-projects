package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.dto.LoginDTO;
import com.wedding.entity.SysAdmin;

/**
 * 管理员服务
 */
public interface SysAdminService extends IService<SysAdmin> {

    /** 登录(使用管理员独立会话),返回token */
    String login(LoginDTO dto);

    /** 按用户名查询 */
    SysAdmin getByUsername(String username);
}
