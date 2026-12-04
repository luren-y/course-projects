package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
@Getter
@Setter
@ToString
public class Material {
    private Long id;
    private String materialNo;
    private String materialName;
    private Long categoryId;
    private String specification;
    private String unit;
    private String supplier;
    private String supplierContact;
    private Integer safeStock;
    private Integer shelfLife;
    private String storageCondition;
    private String description;
    private Date createTime;
    private Date updateTime;

}
