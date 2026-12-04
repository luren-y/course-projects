package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 发表套餐评价请求
 */
@Data
public class ReviewDTO {

    @NotNull(message = "套餐不能为空")
    private Long packageId;

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分须为1-5星")
    @Max(value = 5, message = "评分须为1-5星")
    private Integer rating;

    @NotBlank(message = "请填写评价内容")
    @Size(max = 500, message = "评价内容最长500字")
    private String content;
}
