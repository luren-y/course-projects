package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 预算实体类
 */
@Getter
@Setter
@ToString
//预算报表
public class Budget {
    private Integer id;              // 预算ID
    private String budgetName;       // 预算名称
    private Integer budgetYear;      // 预算年度
    private Integer budgetMonth;     // 预算月份（1-12，null表示全年）
    private String category;         // 预算类别
    private Double budgetAmount;     // 预算金额
    private Double actualAmount;     // 实际金额
    private Integer status;          // 状态（1-有效，0-无效）

    // 构造函数
    public Budget() {
    }

    public Budget(Integer id, String budgetName, Integer budgetYear, Integer budgetMonth,
                  String category, Double budgetAmount, Double actualAmount, Integer status) {
        this.id = id;
        this.budgetName = budgetName;
        this.budgetYear = budgetYear;
        this.budgetMonth = budgetMonth;
        this.category = category;
        this.budgetAmount = budgetAmount;
        this.actualAmount = actualAmount;
        this.status = status;
    }

}
