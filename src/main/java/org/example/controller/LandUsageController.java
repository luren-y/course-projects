package org.example.controller;

import org.example.pojo.LandUsage;
import org.example.service.LandUsageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/landusage")
@CrossOrigin(origins = "*")
public class LandUsageController {

    @Autowired
    private LandUsageService landUsageService;

    // 根据耕地ID获取土地使用情况列表
    @GetMapping("/list/{farmlandId}")
    @ResponseBody
    public List<LandUsage> getLandUsageByFarmlandId(@PathVariable Long farmlandId) {
        return landUsageService.findByFarmlandId(farmlandId);
    }

    // 根据ID获取土地使用情况
    @GetMapping("/get/{id}")
    @ResponseBody
    public LandUsage getLandUsageById(@PathVariable Long id) {
        return landUsageService.findById(id);
    }

    // 新增土地使用情况
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addLandUsage(@RequestBody LandUsage landUsage) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = landUsageService.insert(landUsage);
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

    // 更新土地使用情况
    @PutMapping("/update")
    @ResponseBody
    public Map<String, Object> updateLandUsage(@RequestBody LandUsage landUsage) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = landUsageService.update(landUsage);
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

    // 删除土地使用情况（逻辑删除）
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteLandUsage(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            int count = landUsageService.deleteById(id);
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

    // 计算指定耕地的总使用面积
    @GetMapping("/totalArea/{farmlandId}")
    @ResponseBody
    public Map<String, Object> getTotalUsedArea(@PathVariable Long farmlandId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<LandUsage> landUsages = landUsageService.findByFarmlandId(farmlandId);
            double totalArea = landUsages.stream()
                    .mapToDouble(lu -> lu.getUsedArea() != null ? lu.getUsedArea() : 0.0)
                    .sum();
            result.put("success", true);
            result.put("totalUsedArea", totalArea);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "计算失败: " + e.getMessage());
        }
        return result;
    }

}
