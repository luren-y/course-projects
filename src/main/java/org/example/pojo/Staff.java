package org.example.pojo;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@ToString
public class Staff {
    // 员工ID - 主键，自增
    private Long id;

    // 员工编号 - 唯一标识，非空
    private String staffNo;

    // 员工姓名 - 非空
    private String name;

    // 性别 - 0表示女性，1表示男性
    private Integer gender;

    // 联系电话
    private String phone;

    // 身份证号
    private String idCard;

    // 职位
    private String position;

    // 部门
    private String department;

    // 入职日期
    private Date hireDate;

    // 基本工资
    private BigDecimal salary;

    // 状态 - 1表示在职，0表示离职，默认值为1
    private Integer status;

    // 创建时间 - 默认当前时间
    private Date createTime;

    // 更新时间 - 默认当前时间，更新时自动刷新
    private Date updateTime;

    //生成带参数构造函数


    public Staff(Long id, String staffNo, String name, Integer gender, String phone, String idCard, String position, String department, Date hireDate, BigDecimal salary, Integer status, Date createTime, Date updateTime) {
        this.id = id;
        this.staffNo = staffNo;
        this.name = name;
        this.gender = gender;
        this.phone = phone;
        this.idCard = idCard;
        this.position = position;
        this.department = department;
        this.hireDate = hireDate;
        this.salary = salary;
        this.status = status;


        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public Staff() {

    }
}
