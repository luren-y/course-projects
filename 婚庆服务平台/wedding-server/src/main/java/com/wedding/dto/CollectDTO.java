package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 收藏请求
 */
@Data
public class CollectDTO {

    @NotNull(message = "收藏类型不能为空")
    @Min(value = 1, message = "收藏类型不合法")
    @Max(value = 2, message = "收藏类型不合法")
    private Integer collectType;

    @NotNull(message = "收藏目标不能为空")
    private Long targetId;
}
