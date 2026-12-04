package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class LandUsage {
    private Long id;
    private Long farmlandId;
    private Long cropId;
    private Date startDate;
    private Date endDate;
    private Double usedArea;
    private String plantingDensity;
    private String fertilizerUsed;
    private String pesticideUsed;
    private Double yield;
    private Integer status;
    private Date createTime;

    // 关联字段（创新点）
    private String farmlandName;
    private String cropName;
}
