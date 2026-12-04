package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * AI 套餐推荐请求
 */
@Data
public class AiRecommendDTO {

    @NotNull(message = "请填写预算")
    @Min(value = 1, message = "预算必须大于0")
    private BigDecimal budget;

    /** 婚礼风格(中式/西式/户外/教堂/草坪),可空表示不限制 */
    private String style;

    @NotNull(message = "请填写宾客人数")
    @Min(value = 1, message = "宾客人数至少1人")
    private Integer guestCount;
}
