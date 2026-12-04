// RegisterService.java
package org.example.service;

import org.example.mapper.UserMapper;
import org.example.pojo.User;
import org.example.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class RegisterService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 注册用户
     *
     * @param username 用户名
     * @param password 密码
     * @param email    邮箱
     * @return 注册结果消息
     */
    public String register(String username, String password, String email) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(username);
        if (existingUser != null) {
            return "用户名已存在";
        }

        // 检查邮箱是否已存在
        User existingEmailUser = userMapper.findByEmail(email);
        if (existingEmailUser != null) {
            return "邮箱已被注册";
        }

        // 创建新用户
        User newUser = new User();
        newUser.setUsername(username);

        // 对密码进行加密
        newUser.setPassword(PasswordEncoderUtil.encode(password));
        newUser.setEmail(email);
        newUser.setCreateTime(new Date());

        // 插入数据库
        int result = userMapper.insertUser(newUser);
        if (result > 0) {
            return "注册成功";
        } else {
            return "注册失败，请稍后重试";
        }
    }
}
