package com.wedding.common;

import lombok.Getter;

/**
 * 状态码枚举
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "参数错误"),
    NOT_LOGIN(401, "未登录或登录已过期"),
    NO_PERMISSION(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    ERROR(500, "操作失败");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
