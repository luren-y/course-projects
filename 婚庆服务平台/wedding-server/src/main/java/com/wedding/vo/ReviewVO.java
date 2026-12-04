package com.wedding.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 套餐评价展示
 */
@Data
public class ReviewVO {

    private Long id;
    /** 用户昵称 */
    private String nickname;
    /** 评分1-5 */
    private Integer rating;
    /** 评价内容 */
    private String content;
    private LocalDateTime createTime;
}
