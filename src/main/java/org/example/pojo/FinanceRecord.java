package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString
//财务表
public class FinanceRecord {
    private String id;           // 记录ID，如F2023001
    private String type;         // 记录类型：收入/支出
    private String category;     // 分类：销售收入、设备采购等
    private Double amount;       // 金额
    private String date;         // 记录日期
    private String remark;       // 备注

    // 构造函数
    public FinanceRecord() {
    }

    public FinanceRecord(String id, String type, String category, Double amount, String date, String remark) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.remark = remark;
    }


}
