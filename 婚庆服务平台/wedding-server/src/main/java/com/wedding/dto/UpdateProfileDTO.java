package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 修改个人资料请求
 */
@Data
public class UpdateProfileDTO {

    @Size(max = 20, message = "昵称最长20字符")
    private String nickname;
}
