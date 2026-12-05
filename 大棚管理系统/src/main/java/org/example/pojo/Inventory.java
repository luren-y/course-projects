package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;
@Getter
@Setter
@ToString
public class Inventory {
    private Long id;
    private Long materialId;
    private Long warehouseId;
    private String batchNo;
    private Date productionDate;
    private Date expiryDate;
    private Integer quantity;
    private BigDecimal costPrice;
    private BigDecimal totalValue;
    private String stockPosition;
    private Date createTime;
    private Date updateTime;
    // 扩展字段
    private String materialNo;
    private String materialName;
    private String warehouseNo;
    private String warehouseName;
}
