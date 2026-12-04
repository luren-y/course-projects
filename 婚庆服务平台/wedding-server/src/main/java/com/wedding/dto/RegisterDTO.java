package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 注册请求
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度须为3-20位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度须为6-20位")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Size(max = 20, message = "昵称最长20字符")
    private String nickname;

    /** 密保问题1 */
    @NotBlank(message = "密保问题不能为空")
    private String question1;

    /** 密保问题2 */
    @NotBlank(message = "密保问题不能为空")
    private String question2;

    /** 密保答案1 */
    @NotBlank(message = "密保答案不能为空")
    private String answer1;

    /** 密保答案2 */
    @NotBlank(message = "密保答案不能为空")
    private String answer2;
}
