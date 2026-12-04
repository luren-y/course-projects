package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 找回密码请求(密保答案验证通过后重置密码)
 */
@Data
public class ForgetPasswordDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密保答案1 */
    @NotBlank(message = "密保答案不能为空")
    private String answer1;

    /** 密保答案2 */
    @NotBlank(message = "密保答案不能为空")
    private String answer2;

    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度须为6-20位")
    private String newPassword;
}
