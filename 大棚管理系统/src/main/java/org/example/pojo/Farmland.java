package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Farmland {
    private Long id;
    private String farmlandNo;
    private String name;
    private String location;
    private Double totalArea;
    private Double cultivatedArea;
    private String soilType;
    private Double phValue;
    private Double organicMatter;
    private Boolean irrigationFacility;
    private Integer status;
    private String createTime;
    private String updateTime;
}
