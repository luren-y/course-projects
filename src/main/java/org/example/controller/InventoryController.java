package org.example.controller;

import org.example.pojo.*;
import org.example.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    // 获取库存统计信息
    @GetMapping("/statistics")
    @ResponseBody
    public Map<String, Object> getInventoryStatistics() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取总库存数
            int totalInventories = inventoryService.getInventoryCount();

            // 获取物资种类数
            int materialTypes = inventoryService.getMaterialCount();

            // 获取仓库数量
            int warehouses = inventoryService.getWarehouseCount();

            // 获取预警库存数（需要在Service中实现相应方法）
            int warningInventories = inventoryService.getWarningInventoryCount();

            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalInventories", totalInventories);
            statistics.put("materialTypes", materialTypes);
            statistics.put("warehouses", warehouses);
            statistics.put("warningInventories", warningInventories);

            result.put("success", true);
            result.put("data", statistics);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取统计信息失败: " + e.getMessage());
        }
        return result;
    }

    //inventory 库存管理
    // 库存列表页面
    @GetMapping("/list/page")
    public String inventoryPage() {
        return "inventory";
    }
    // 获取库存列表
    @GetMapping("/list")
    @ResponseBody
    public Map<String, Object> getInventoryList() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Inventory> inventories = inventoryService.getInventoryList();
            int total = inventoryService.getInventoryCount();
            result.put("success", true);
            result.put("data", inventories);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取库存列表失败: " + e.getMessage());
        }
        return result;
//        return inventoryService.getInventoryList();
    }
    // 获取库存总数
    @GetMapping("/count")
    @ResponseBody
    public Map<String, Object> getInventoryCount() {
        Map<String, Object> result = new HashMap<>();
        try {
            int total = inventoryService.getInventoryCount();
            result.put("success", true);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取库存总数失败: " + e.getMessage());
        }
        return result;
    }
    // 获取库存详情
    @GetMapping("/get/{id}")
    @ResponseBody
    public Map<String, Object> getInventoryById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Inventory inventory = inventoryService.getInventoryById(id);
            if (inventory != null) {
                result.put("success", true);
                result.put("data", inventory);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的库存记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取库存详情失败: " + e.getMessage());
        }
        return result;
    }
    // 添加库存
    @PostMapping("/add")
    @ResponseBody
    public Map<String, Object> addInventory(@RequestBody Inventory inventory) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 验证必要字段 - 修改为验证编号而不是ID
            if (inventory.getMaterialNo() == null || inventory.getMaterialNo().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "物资编号不能为空");
                return result;
            }

            if (inventory.getWarehouseNo() == null || inventory.getWarehouseNo().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "仓库编号不能为空");
                return result;
            }

            // 根据编号查找对应的物资和仓库ID
            Material material = inventoryService.getMaterialByNo(inventory.getMaterialNo());
            Warehouse warehouse = inventoryService.getWarehouseByNo(inventory.getWarehouseNo());

            if (material == null) {
                result.put("success", false);
                result.put("message", "物资编号不存在，请检查后重试。");
                return result;
            }

            if (warehouse == null) {
                result.put("success", false);
                result.put("message", "仓库编号不存在，请检查后重试。");
                return result;
            }

            // 设置关联的ID
            inventory.setMaterialId(material.getId());
            inventory.setWarehouseId(warehouse.getId());

            inventoryService.addInventory(inventory);
            result.put("success", true);
            result.put("message", "新增库存成功");
        } catch (DataIntegrityViolationException e) { // 捕获外键约束异常
            String message = "新增库存失败: ";
            if (e.getMessage().contains("inventory_ibfk_1")) {
                message += "物资ID不存在，请检查后重试。";
            } else if (e.getMessage().contains("inventory_ibfk_2")) { // 假设这是仓库的外键约束
                message += "仓库ID不存在，请检查后重试。";
            } else {
                message += "数据违反了完整性约束。";
            }
            result.put("success", false);
            result.put("message", message);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增库存失败: " + e.getMessage());
        }
        return result;
    }
    // 更新库存
    @PutMapping("/update/{id}")
    @ResponseBody
    public Map<String, Object> updateInventory(@PathVariable Long id, @RequestBody Inventory inventory) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventory.setId(id);

            // 如果提供了编号，则根据编号查找对应的ID
            if (inventory.getMaterialNo() != null && !inventory.getMaterialNo().trim().isEmpty()) {
                Material material = inventoryService.getMaterialByNo(inventory.getMaterialNo());
                if (material == null) {
                    result.put("success", false);
                    result.put("message", "物资编号不存在，请检查后重试。");
                    return result;
                }
                inventory.setMaterialId(material.getId());
            }

            if (inventory.getWarehouseNo() != null && !inventory.getWarehouseNo().trim().isEmpty()) {
                Warehouse warehouse = inventoryService.getWarehouseByNo(inventory.getWarehouseNo());
                if (warehouse == null) {
                    result.put("success", false);
                    result.put("message", "仓库编号不存在，请检查后重试。");
                    return result;
                }
                inventory.setWarehouseId(warehouse.getId());
            }

            inventoryService.updateInventory(inventory);
            result.put("success", true);
            result.put("message", "更新库存成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新库存失败: " + e.getMessage());
        }
        return result;
    }
    // 删除库存
    @DeleteMapping("/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteInventory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteInventory(id);
            result.put("success", true);
            result.put("message", "删除库存成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除库存失败: " + e.getMessage());
        }
        return result;
    }
    // 搜索库存
    @GetMapping("/search")
    @ResponseBody
    public Map<String, Object> searchInventories(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Inventory> inventories = inventoryService.searchInventories(keyword);
            result.put("success", true);
            result.put("data", inventories);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索库存失败: " + e.getMessage());
        }
        return result;
    }

    //Material 物资管理
//获取物资列表
    @GetMapping("/materials")
    @ResponseBody
    public Map<String, Object> getMaterials() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Material> materials = inventoryService.getMaterialList();
            int total = inventoryService.getMaterialCount();

            result.put("success", true);
            result.put("data", materials);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取物资列表失败: " + e.getMessage());
        }
        return result;
    }

    //添加物资
    @PostMapping("/materials")
    @ResponseBody
    public Map<String, Object> addMaterial(@RequestBody Material material) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.addMaterial(material);
            result.put("success", true);
            result.put("message", "新增物资成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增物资失败: " + e.getMessage());
        }
        return result;
    }

    //修改物资
    @PutMapping("/materials/{id}")
    @ResponseBody
    public Map<String, Object> updateMaterial(@PathVariable Long id, @RequestBody Material material) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 设置ID
            try {
                java.lang.reflect.Field idField = material.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(material, id);
            } catch (Exception ex) {
                // 如果无法设置ID，则忽略
            }
            inventoryService.updateMaterial(material);
            result.put("success", true);
            result.put("message", "修改物资成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改物资失败: " + e.getMessage());
        }
        return result;
    }

    //删除物资
    @DeleteMapping("/materials/{id}")
    @ResponseBody
    public Map<String, Object> deleteMaterial(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteMaterial(id);
            result.put("success", true);
            result.put("message", "删除物资成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除物资失败: " + e.getMessage());
        }
        return result;
    }

    //查询物资
    @GetMapping("/materials/{id}")
    @ResponseBody
    public Map<String, Object> getMaterial(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Material material = inventoryService.getMaterialById(id);
            if (material != null) {
                result.put("success", true);
                result.put("data", material);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的物资记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询物资失败: " + e.getMessage());
        }
        return result;
    }

    // 搜索物资
    @GetMapping("/materials/search")
    @ResponseBody
    public Map<String, Object> searchMaterials(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Material> materials = inventoryService.searchMaterials(keyword);
            result.put("success", true);
            result.put("data", materials);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索物资失败: " + e.getMessage());
        }
        return result;
    }



    //MateriaCategory 物资分类
    //获取物资分类
    @GetMapping("/categories")
    @ResponseBody
    public Map<String, Object> getCategories() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<MaterialCategory> categories = inventoryService.getCategoryList();
            int total = inventoryService.getCategoryCount();

            result.put("success", true);
            result.put("data", categories);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取物资分类列表失败: " + e.getMessage());
        }
        return result;
    }

    //添加物资分类
    @PostMapping("/categories")
    @ResponseBody
    public Map<String, Object> addCategory(@RequestBody MaterialCategory category) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.addCategory(category);
            result.put("success", true);
            result.put("message", "新增物资分类成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增物资分类失败: " + e.getMessage());
        }
        return result;
    }

    //修改物资分类
    @PutMapping("/categories/{id}")
    @ResponseBody
    public Map<String, Object> updateCategory(@PathVariable Long id, @RequestBody MaterialCategory category) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 设置ID
            try {
                java.lang.reflect.Field idField = category.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(category, id);
            } catch (Exception ex) {
                // 如果无法设置ID，则忽略
            }
            inventoryService.updateCategory(category);
            result.put("success", true);
            result.put("message", "修改物资分类成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改物资分类失败: " + e.getMessage());
        }
        return result;
    }

    //删除物资分类
    @DeleteMapping("/categories/{id}")
    @ResponseBody
    public Map<String, Object> deleteCategory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteCategory(id);
            result.put("success", true);
            result.put("message", "删除物资分类成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除物资分类失败: " + e.getMessage());
        }
        return result;
    }

    //查询物资分类
    @GetMapping("/categories/{id}")
    @ResponseBody
    public Map<String, Object> getCategory(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Object category = inventoryService.getCategoryById(id);
            if (category != null) {
                result.put("success", true);
                result.put("data", category);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的物资分类记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询物资分类失败: " + e.getMessage());
        }
        return result;
    }


    //Warehouse 仓库管理
    //获取仓库列表
    @GetMapping("/warehouses")
    @ResponseBody
    public Map<String, Object> getWarehouses() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Warehouse> warehouses = inventoryService.getWarehouseList();
            int total = inventoryService.getWarehouseCount();

            result.put("success", true);
            result.put("data", warehouses);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取仓库列表失败: " + e.getMessage());
        }
        System.out.println(result);
        return result;
    }

    //添加仓库
    @PostMapping("/warehouses")
    @ResponseBody
    public Map<String, Object> addWarehouse(@RequestBody Warehouse warehouse) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("warehouse:"+warehouse);
            // 后端验证必要字段
            if (warehouse.getWarehouseNo() == null || warehouse.getWarehouseNo().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "仓库编号不能为空");
                return result; // 直接返回错误信息
            }

            if (warehouse.getWarehouseName() == null || warehouse.getWarehouseName().trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "仓库名称不能为空");
                return result; // 直接返回错误信息
            }

            inventoryService.addWarehouse(warehouse);
            result.put("success", true);
            result.put("message", "新增仓库成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增仓库失败: " + e.getMessage());
        }
        return result;
    }

    //修改仓库
    @PutMapping("/warehouses/{id}")
    @ResponseBody
    public Map<String, Object> updateWarehouse(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        Map<String, Object> result = new HashMap<>();
        try {
            warehouse.setId(id);
            inventoryService.updateWarehouse(warehouse);
            result.put("success", true);
            result.put("message", "修改仓库成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改仓库失败: " + e.getMessage());
        }
        return result;
    }

    //删除仓库
    @DeleteMapping("/warehouses/{id}")
    @ResponseBody
    public Map<String, Object> deleteWarehouse(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteWarehouse(id);
            result.put("success", true);
            result.put("message", "删除仓库成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除仓库失败: " + e.getMessage());
        }
        return result;
    }

    //搜索仓库
    @GetMapping("/warehouses/search")
    @ResponseBody
    public Map<String, Object> searchWarehouses(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Warehouse> warehouses = inventoryService.searchWarehouses(keyword);
            result.put("success", true);
            result.put("data", warehouses);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索仓库失败: " + e.getMessage());
        }
        return result;
    }
    //获取仓库
    @GetMapping("/warehouses/{id}")
    @ResponseBody
    public Map<String, Object> getWarehouse(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Warehouse warehouse = inventoryService.getWarehouseById(id);
            if (warehouse != null) {
                result.put("success", true);
                result.put("data", warehouse);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的仓库记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询仓库失败: " + e.getMessage());
        }
        return result;
    }

    //查询是否有重复的仓库编号
    @GetMapping("/warehouses/checkNo/{warehouseNo}")
    @ResponseBody
    public Map<String, Object> checkWarehouseNo(@PathVariable String warehouseNo, @RequestParam(required = false) Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 查询是否有重复的仓库编号
            List<Warehouse> warehouses = inventoryService.searchWarehouses(warehouseNo);

            boolean exists = false;
            if (warehouses != null && !warehouses.isEmpty()) {
                // 如果是编辑操作，需要排除自身
                if (id != null) {
                    for (Warehouse obj : warehouses) {
                        if (obj instanceof Map) {
                            Map<?, ?> warehouseMap = (Map<?, ?>) obj;
                            Object Id = warehouseMap.get("id");
                            if (Id != null && !Id.equals(id)) {
                                exists = true;
                                break;
                            }
                        }
                    }
                } else {
                    // 新增操作，只要存在就重复
                    exists = true;
                }
            }

            result.put("success", true);
            result.put("exists", exists);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "检查仓库编号失败: " + e.getMessage());
        }
        return result;
    }


    //InboundOrder 入库单
    //获取入库单
    @GetMapping("/inbounds")
    @ResponseBody
    public Map<String, Object> getInbounds() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<InboundOrder> inbounds = inventoryService.getInboundOrderList();
            int total = inventoryService.getInboundOrderCount();

            result.put("success", true);
            result.put("data", inbounds);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取入库单列表失败: " + e.getMessage());
        }
        return result;
    }

    //添加入库单
    @PostMapping("/inbounds")
    @ResponseBody
    public Map<String, Object> addInbound(@RequestBody InboundOrder inboundOrder) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 验证操作员ID是否存在（如果提供了操作员ID）
            if (inboundOrder.getOperatorId() != null && inboundOrder.getOperatorId() > 0) {
                // 需要验证操作员是否存在，这里假设有一个方法来验证
//                 boolean operatorExists = inventoryService.isStaffExists(inboundOrder.getOperatorId());
//                 if (!operatorExists) {
//                     result.put("success", false);
//                     result.put("message", "操作员ID不存在，请检查后重试。");
//                     return result;
//                 }
            } else {
                // 如果操作员ID无效或为空，则设为null
                inboundOrder.setOperatorId(null);
            }

            // 如果没有设置入库时间，则使用当前时间
            if (inboundOrder.getInboundTime() == null) {
                inboundOrder.setInboundTime(new Date());
            }

            // 如果没有设置总金额，则根据数量和单价计算
            if (inboundOrder.getTotalAmount() == null &&
                    inboundOrder.getQuantity() != null &&
                    inboundOrder.getUnitPrice() != null) {
                inboundOrder.setTotalAmount(
                        new BigDecimal(inboundOrder.getQuantity())
                                .multiply(inboundOrder.getUnitPrice())
                );
            }

            inventoryService.addInboundOrder(inboundOrder);
            result.put("success", true);
            result.put("message", "新增入库单成功");
        } catch (Exception e) {
            result.put("success", false);
            System.out.println("!!!!!inboundOder:"+inboundOrder);
            result.put("message", "新增入库单失败: " + e.getMessage());
        }
        return result;
    }

    //修改入库单
    @PutMapping("/inbounds/{id}")
    @ResponseBody
    public Map<String, Object> updateInbound(@PathVariable Long id, @RequestBody InboundOrder inboundOrder) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 设置ID
            try {
                java.lang.reflect.Field idField = inboundOrder.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(inboundOrder, id);
            } catch (Exception ex) {
                // 如果无法设置ID，则忽略
            }
            inventoryService.updateInboundOrder(inboundOrder);
            result.put("success", true);
            result.put("message", "修改入库单成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改入库单失败: " + e.getMessage());
        }
        return result;
    }

    // 根据ID获取入库单
    @GetMapping("/inbounds/{id}")
    @ResponseBody
    public Map<String, Object> getInboundById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            InboundOrder inboundOrder = inventoryService.getInboundOrderById(id);
            if (inboundOrder != null) {
                result.put("success", true);
                result.put("data", inboundOrder);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的入库单记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取入库单信息失败: " + e.getMessage());
        }
        return result;
    }

    //删除入库单
    @DeleteMapping("/inbounds/{id}")
    @ResponseBody
    public Map<String, Object> deleteInbound(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteInboundOrder(id);
            result.put("success", true);
            result.put("message", "删除入库单成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除入库单失败: " + e.getMessage());
        }
        return result;
    }

    //搜索入库单
    @GetMapping("/inbounds/search")
    @ResponseBody
    public Map<String, Object> searchInbounds(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<InboundOrder> inbounds = inventoryService.searchInboundOrders(keyword);
            result.put("success", true);
            result.put("data", inbounds);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索入库单失败: " + e.getMessage());
        }
        return result;
    }


    //OutboundOrder 出库单
    //获取出库单
    @GetMapping("/outbounds")
    @ResponseBody
    public Map<String, Object> getOutbounds() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<OutboundOrder> outbounds = inventoryService.getOutboundOrderList();
            int total = inventoryService.getOutboundOrderCount();

            result.put("success", true);
            result.put("data", outbounds);
            result.put("total", total);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取出库单列表失败: " + e.getMessage());
        }
        return result;
    }



    //添加出库单
    @PostMapping("/outbounds")
    @ResponseBody
    public Map<String, Object> addOutbound(@RequestBody OutboundOrder outboundOrder) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.addOutboundOrder(outboundOrder);
            result.put("success", true);
            result.put("message", "新增出库单成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "新增出库单失败: " + e.getMessage());
        }
        return result;
    }

    //修改出库单
    @PutMapping("/outbounds/{id}")
    @ResponseBody
    public Map<String, Object> updateOutbound(@PathVariable Long id, @RequestBody OutboundOrder outboundOrder) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 设置ID
            try {
                java.lang.reflect.Field idField = outboundOrder.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(outboundOrder, id);
            } catch (Exception ex) {
                // 如果无法设置ID，则忽略
            }
            inventoryService.updateOutboundOrder(outboundOrder);
            result.put("success", true);
            result.put("message", "修改出库单成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "修改出库单失败: " + e.getMessage());
        }
        return result;
    }

    //删除出库单
    @DeleteMapping("/outbounds/{id}")
    @ResponseBody
    public Map<String, Object> deleteOutbound(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            inventoryService.deleteOutboundOrder(id);
            result.put("success", true);
            result.put("message", "删除出库单成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除出库单失败: " + e.getMessage());
        }
        return result;
    }

    // 根据ID获取出库单
    @GetMapping("/outbounds/{id}")
    @ResponseBody
    public Map<String, Object> getOutboundById(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            OutboundOrder outboundOrder = inventoryService.getOutboundOrderById(id);
            if (outboundOrder != null) {
                result.put("success", true);
                result.put("data", outboundOrder);
            } else {
                result.put("success", false);
                result.put("message", "未找到指定的出库单记录");
            }
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "查询出库单失败: " + e.getMessage());
        }
        return result;
    }


    //搜索出库单
    @GetMapping("/outbounds/search")
    @ResponseBody
    public Map<String, Object> searchOutbounds(@RequestParam String keyword) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<OutboundOrder> outbounds = inventoryService.searchOutboundOrders(keyword);
            result.put("success", true);
            result.put("data", outbounds);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索出库单失败: " + e.getMessage());
        }
        return result;
    }

}
