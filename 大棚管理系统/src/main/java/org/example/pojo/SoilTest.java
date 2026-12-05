package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

@Getter
@Setter
@ToString
public class SoilTest {
    private Long id;
    private Long farmlandId;
    private Date testDate;
    private String tester;
    private Double phValue;
    private Double nitrogen;
    private Double phosphorus;
    private Double potassium;
    private Double organicMatter;
    private String recommendations;
    private String testReport;
    private Date createTime;

    // 关联字段（创新点）
    private String farmlandName;
}
