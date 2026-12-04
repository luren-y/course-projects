package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 新人用户
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** BCrypt加密密码 */
    @JsonIgnore
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像(C级预留) */
    private String avatar;

    /** 手机号 */
    private String phone;

    /** 密保问题 */
    private String securityQuestion;

    /** 密保答案(BCrypt加密) */
    @JsonIgnore
    private String securityAnswer;

    /** 1启用/0禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 软删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
