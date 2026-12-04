package com.wedding.init;

import com.wedding.entity.SysAdmin;
import com.wedding.service.SysAdminService;
import com.wedding.utils.PasswordUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 管理员初始化:启动时若 sys_admin 为空,自动创建默认账号 admin/123456
 */
@Slf4j
@Component
@Order(1)
public class AdminInitializer implements ApplicationRunner {

    @Autowired
    private SysAdminService adminService;

    @Override
    public void run(ApplicationArguments args) {
        long count = adminService.count();
        if (count > 0) {
            return;
        }
        SysAdmin admin = new SysAdmin();
        admin.setUsername("admin");
        admin.setPassword(PasswordUtils.encode("123456"));
        admin.setNickname("超级管理员");
        admin.setRole("admin");
        adminService.save(admin);
        log.info("已初始化默认管理员账号: admin / 123456");
    }
}
