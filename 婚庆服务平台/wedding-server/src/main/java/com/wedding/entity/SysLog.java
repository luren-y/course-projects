package com.wedding.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员操作审计日志(只增不改不删,无软删除)
 */
@Data
@TableName("sys_log")
public class SysLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 管理员ID */
    private Long adminId;

    /** 管理员用户名 */
    private String username;

    /** 操作描述 */
    private String operation;

    /** 请求方法(类名.方法名) */
    private String method;

    /** 请求参数(JSON) */
    private String params;

    /** 操作IP */
    private String ip;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
