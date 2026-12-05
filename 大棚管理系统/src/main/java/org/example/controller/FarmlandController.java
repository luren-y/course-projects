package org.example.controller;

import org.example.pojo.Farmland;
import org.example.service.FarmlandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/farmland")
@CrossOrigin(origins = "*")
public class FarmlandController {

    @Autowired
    private FarmlandService farmlandService;

    // 跳转到耕地管理页面
    @GetMapping("/list/page")
    public String listPage() {
        return "farmland";
    }

    // 获取所有耕地信息
    @GetMapping("/list")
    @ResponseBody
    public List<Farmland> getAllFarmland() {
        return farmlandService.getAllFarmland();
    }

    // 根据ID获取耕地信息
    @GetMapping("/get/{id}")
    @ResponseBody
    public Farmland getFarmlandById(@PathVariable Long id) {
        return farmlandService.findById(id);
    }

    // 根据编号获取耕地信息
    @GetMapping("/{farmlandNo}")
    @ResponseBody
    public Farmland getFarmlandByFarmlandNo(@PathVariable String farmlandNo) {
        return farmlandService.findByFarmlandNo(farmlandNo);
    }

    // 根据耕地名称获取耕地信息
    @GetMapping("/name/{name}")
    @ResponseBody
    public Farmland getFarmlandByName(@PathVariable String name) {
        return farmlandService.findByName(name);
    }

    @GetMapping("/search")
    @ResponseBody
    public List<Farmland> searchFarmlands(@RequestParam String keyword) {
        // 获取所有耕地数据
        List<Farmland> allFarmlands = farmlandService.getAllFarmland();

        // 根据关键字过滤数据（耕地编号或耕地名称）
        return allFarmlands.stream()
                .filter(farmland ->
                        (farmland.getFarmlandNo() != null && farmland.getFarmlandNo().contains(keyword)) ||
                                (farmland.getName() != null && farmland.getName().contains(keyword))
                )
                .collect(Collectors.toList());
    }

    // 添加耕地信息
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addFarmland(@RequestBody Farmland farmland) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查编号是否已存在
            Farmland existing = farmlandService.findByFarmlandNo(farmland.getFarmlandNo());
            if (existing != null) {
                result.put("success", false);
                result.put("message", "耕地编号已存在，请使用其他编号");
                return result;
            }
            int res = farmlandService.insert(farmland);
            if (res > 0) {
                result.put("success", true);
                result.put("message", "添加成功");
            } else if (res == -1) {
                result.put("success", false);
                result.put("message", "耕地编号已存在");
            } else {
                result.put("success", false);
                result.put("message", "添加失败");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "添加失败: " + e.getMessage());
        }
        return result;
    }

    // 修改耕地信息
    @PutMapping("/update")
    @ResponseBody
    public Map<String, Object> updateFarmland(@RequestBody Farmland farmland) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 检查编号是否已存在
            Farmland existing = farmlandService.findByFarmlandNo(farmland.getFarmlandNo());
            if (existing != null && !existing.getId().equals(farmland.getId())) {
                result.put("success", false);
                result.put("message", "耕地编号已存在，请使用其他编号");
                return result;
            }
            int res = farmlandService.update(farmland);
            if (res > 0) {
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

    // 删除耕地信息
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteFarmland(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            int res = farmlandService.deleteById(id);
            if (res > 0) {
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
