package com.wedding.dto;

import lombok.Data;

import javax.validation.constraints.Future;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 提交预约请求
 */
@Data
public class BookDTO {

    @NotNull(message = "请选择套餐")
    private Long packageId;

    @NotNull(message = "请选择婚礼日期")
    @Future(message = "婚礼日期必须为未来日期")
    private LocalDate weddingDate;

    @NotNull(message = "请填写宾客人数")
    @Min(value = 1, message = "宾客人数至少1人")
    private Integer guestCount;

    @Size(max = 500, message = "备注最长500字符")
    private String remark;
}
