package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

//报表配置实体类
@Getter
@Setter
@ToString
public class ReportConfig {
    private Integer id;             // 配置ID
    private String reportType;      // 报表类型（income, expense, net, profit等）
    private String configName;      // 配置名称
    private String configData;      // 报表配置数据（JSON格式）

    // 构造函数
    public ReportConfig() {
    }

    public ReportConfig(Integer id, String reportType, String configName, String configData) {
        this.id = id;
        this.reportType = reportType;
        this.configName = configName;
        this.configData = configData;
    }

}
