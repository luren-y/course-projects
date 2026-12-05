// UserMapper.java
package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.pojo.User;

public interface UserMapper {
    // 添加根据用户名和密码查询用户
    User findByUsernameAndPassword(@Param("username") String username);

    // 添加根据用户名查询用户的方法是否存在
    User findByUsername(@Param("username") String username);

    // 添加根邮箱查看用户是否存在
    User findByEmail(@Param("email") String email);

    // 添加插入用户的方法
    int insertUser(User user);


}
