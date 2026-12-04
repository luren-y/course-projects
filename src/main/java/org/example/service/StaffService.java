package org.example.service;

import org.example.pojo.Staff;

import java.util.List;

public interface StaffService {
    //根据员工号查询员工信息
    Staff getStaffByStaffNo(String staffNo);

    //    根据职位查询员工信息
    List<Staff> getStaffByPosition(String position);

    //根据部门查询员工信息
    List<Staff> getStaffByDepartment(String department);

    //查询所有员工信息
    List<Staff> getAllStaff();

    //添加员工信息
    int addStaff(Staff staff);

    //删除员工信息
    int deleteStaff(String staffNo);

    //修改员工信息
    int updateStaff(Staff staff);


}
