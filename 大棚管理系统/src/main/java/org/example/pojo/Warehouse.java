package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;
@Getter
@Setter
@ToString
public class Warehouse {
    private Long id;
    private String warehouseNo;
    private String warehouseName;
    private String location;
    private BigDecimal area;
    private String administrator;
    private String phone;
    private String storageCondition;
    private Boolean status;
    private Date createTime;
    private Date updateTime;

}
