package org.example.mapper;

import org.example.pojo.Staff;

import java.util.List;

public interface StaffMapper {
    //根据员工号查询员工信息
    Staff selectByStaffNo(String staffNo);

    //根据职位查询员工信息
    List<Staff> selectByPosition(String position);

    //根据部门查询员工信息
    List<Staff> selectByDepartment(String department);

    //查询所有员工信息
    List<Staff> selectAll();

    //添加员工信息
    int insert(Staff staff);

    //删除员工信息
    int delete(String staffNo);

    //修改员工信息
    int update(Staff staff);


}
