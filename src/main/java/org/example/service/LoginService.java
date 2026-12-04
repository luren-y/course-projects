// LoginService.java
package org.example.service;

import org.example.mapper.UserMapper;
import org.example.pojo.User;
import org.example.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    @Autowired
    private UserMapper userMapper;

    public User authenticate(String username, String password) {
        //根据用户名查询用户
        User user = userMapper.findByUsername(username);
        //将密码解密并验证是否正确
        if (user != null && PasswordEncoderUtil.matches(password, user.getPassword())) {
            return user;
        }
        return null;
    }
}
