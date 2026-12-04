package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class OutboundOrder {
    private Long id;
    private String orderNo;
    private Long warehouseId;
    private Long materialId;
    private String batchNo;
    private Integer quantity;
    private String purpose;
    private String recipient;
    private Date outboundTime;
    private Long operatorId;
    private String remarks;
    private Integer status;
    private Date createTime;
}
