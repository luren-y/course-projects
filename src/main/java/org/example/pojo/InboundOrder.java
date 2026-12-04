package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@ToString
public class InboundOrder {
    private Long id;
    private String orderNo;
    private Long warehouseId;
    private Long materialId;
    private String batchNo;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String supplier;
    private Date inboundTime;
    private Long operatorId;
    private String remarks;
    private Integer status;
    private Date createTime;
}
