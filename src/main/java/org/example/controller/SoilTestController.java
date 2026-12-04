package org.example.controller;

import org.example.pojo.SoilTest;
import org.example.service.SoilTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/soiltest")
@CrossOrigin(origins = "*")
public class SoilTestController {

    @Autowired
    private SoilTestService soilTestService;

    // 根据耕地ID获取土壤检测记录列表
    @GetMapping("/list/{farmlandId}")
    @ResponseBody
    public List<SoilTest> getSoilTestByFarmlandId(@PathVariable Long farmlandId) {
        return soilTestService.findByFarmlandId(farmlandId);
    }

    // 根据ID获取土壤检测记录
    @GetMapping("/get/{id}")
    @ResponseBody
    public SoilTest getSoilTestById(@PathVariable Long id) {
        return soilTestService.findById(id);
    }

    // 新增土壤检测记录
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addSoilTest(@RequestBody SoilTest soilTest) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = soilTestService.insert(soilTest);
            if (count > 0) {
                result.put("success", true);
                result.put("message", "新增成功");
            } else {
                result.put("success", false);
                result.put("message", "新增失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增失败: " + e.getMessage());
        }
        return result;
    }

    // 更新土壤检测记录
    @PutMapping("/update")
    @ResponseBody
    public Map<String, Object> updateSoilTest(@RequestBody SoilTest soilTest) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = soilTestService.update(soilTest);
            if (count > 0) {
                result.put("success", true);
                result.put("message", "更新成功");
            } else {
                result.put("success", false);
                result.put("message", "更新失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        return result;
    }

    // 删除土壤检测记录（逻辑删除）
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteSoilTest(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = soilTestService.deleteById(id);
            if (count > 0) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        return result;
    }
}
