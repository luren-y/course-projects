package org.example.controller;

import org.example.pojo.Staff;
import org.example.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/staff")
@CrossOrigin(origins = "*")
public class StaffController {

    @Autowired
    private StaffService staffService;

    @RequestMapping("/user.do")
    public String user() {
        return "user";
    }

    // 获取所有员工
    @GetMapping
    public List<Staff> getAllStaff() {
        return staffService.getAllStaff();
    }

    // 根据员工号获取员工
    @GetMapping("/{staffNo}")
    public Staff getStaffByStaffNo(@PathVariable String staffNo) {
        return staffService.getStaffByStaffNo(staffNo);
    }

    // 根据职位获取员工
    @GetMapping("/position/{position}")
    public List<Staff> getStaffByPosition(@PathVariable String position) {
        return staffService.getStaffByPosition(position);
    }

    // 添加员工
    @PostMapping
    public int addStaff(@RequestBody Staff staff) {
        return staffService.addStaff(staff);
    }

    // 更新员工


    @PutMapping("/{staffNo}")
    public int updateStaff(@PathVariable String staffNo, @RequestBody Staff staff) {
        // 确保 staff 对象中有正确的 staffNo
        staff.setStaffNo(staffNo);
        return staffService.updateStaff(staff);
    }


    // 删除员工
    @DeleteMapping("/{staffNo}")
    public int deleteStaff(@PathVariable String staffNo) {
        return staffService.deleteStaff(staffNo);
    }


}
