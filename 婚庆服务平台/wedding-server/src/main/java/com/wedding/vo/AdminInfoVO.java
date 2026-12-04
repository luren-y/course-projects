package com.wedding.vo;

import lombok.Data;

/**
 * 管理员信息
 */
@Data
public class AdminInfoVO {

    private Long id;
    private String username;
    private String nickname;
    private String role;
}
