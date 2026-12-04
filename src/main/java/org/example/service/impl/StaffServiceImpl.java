package org.example.service.impl;

import org.example.mapper.StaffMapper;
import org.example.pojo.Staff;
import org.example.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaffServiceImpl implements StaffService {

    @Autowired
    private StaffMapper staffMapper;

    @Override
    public Staff getStaffByStaffNo(String staffNo) {
        if (staffNo == null || staffNo.trim().isEmpty()) {
            throw new IllegalArgumentException("员工编号不能为空");
        }
        return staffMapper.selectByStaffNo(staffNo);
    }

    @Override
    public List<Staff> getStaffByPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("职位不能为空");
        }
        return staffMapper.selectByPosition(position);
    }

    @Override
    public List<Staff> getStaffByDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new IllegalArgumentException("部门不能为空");
        }
        return staffMapper.selectByDepartment(department);
    }

    @Override
    public List<Staff> getAllStaff() {
        return staffMapper.selectAll();
    }

    @Override
    public int addStaff(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("员工信息不能为空");
        }

        // 如果员工编号为空，则自动生成
        if (staff.getStaffNo() == null || staff.getStaffNo().trim().isEmpty()) {
            // 生成唯一的员工编号，例如：STF + 时间戳
            String staffNo = "STF" + System.currentTimeMillis();
            staff.setStaffNo(staffNo);
        }

        // 检查员工编号是否已存在
        Staff existingStaff = staffMapper.selectByStaffNo(staff.getStaffNo());
        if (existingStaff != null) {
            throw new IllegalArgumentException("员工编号已存在，无法添加重复员工");
        }

        // 执行插入操作
        return staffMapper.insert(staff);
    }

    @Override
    public int deleteStaff(String staffNo) {
        if (staffNo == null || staffNo.trim().isEmpty()) {
            throw new IllegalArgumentException("员工编号不能为空");
        }
        return staffMapper.delete(staffNo);
    }


    @Override
    public int updateStaff(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("员工信息不能为空");
        }
        // 检查员工是否存在
        if (staff.getStaffNo() == null || staff.getStaffNo().trim().isEmpty()) {
            throw new IllegalArgumentException("员工编号不能为空");
        }

        Staff existingStaff = staffMapper.selectByStaffNo(staff.getStaffNo());
        if (existingStaff == null) {
            throw new IllegalArgumentException("员工不存在");
        }

        return staffMapper.update(staff);
    }

}
