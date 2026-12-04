package org.example.service;

import org.example.pojo.*;

import java.util.List;

/**
 * 库存管理服务接口
 */
public interface InventoryService {

    // 获取预警库存总数
    int getWarningInventoryCount();

    // Inventory 库存管理
    List<Inventory> getInventoryList(); // 获取库存列表

    List<Inventory> getInventoryList(int offset, int limit); // 获取分页库存列表

    int getInventoryCount(); // 获取库存总数

    void addInventory(Inventory inventory); // 添加新的库存记录

    void updateInventory(Inventory inventory); // 更新库存记录

    Inventory getInventoryById(Long id); // 根据ID获取库存记录

    void deleteInventory(Long id); // 删除库存记录

    List<Inventory> searchInventories(String keyword); // 搜索库存记录

    Material getMaterialByNo(String materialNo); // 根据编号获取物资记录

    Warehouse getWarehouseByNo(String warehouseNo); // 根据编号获取仓库记录

    // Material 物资管理
    List<Material> getMaterialList(); // 获取物资列表

    List<Material> getMaterialList(int offset, int limit); // 获取分页物资列表

    int getMaterialCount(); // 获取物资总数

    void addMaterial(Material material); // 添加新的物资记录

    void updateMaterial(Material material); // 更新物资记录

    Material getMaterialById(Long id); // 根据ID获取物资记录

    void deleteMaterial(Long id); // 删除物资记录

    List<Material> searchMaterials(String keyword); // 搜索物资记录

    // MaterialCategory 物资分类
    List<MaterialCategory> getCategoryList(); // 获取物资分类列表

    List<MaterialCategory> getCategoryList(int offset, int limit); // 获取分页物资分类列表

    int getCategoryCount(); // 获取物资分类总数

    void addCategory(MaterialCategory category); // 添加新的物资分类记录

    void updateCategory(MaterialCategory category); // 更新物资分类记录

    MaterialCategory getCategoryById(Long id); // 根据ID获取物资分类记录

    void deleteCategory(Long id); // 删除物资分类记录

    List<MaterialCategory> searchCategories(String keyword); // 搜索物资分类记录

    // Warehouse 仓库管理
    List<Warehouse> getWarehouseList(); // 获取仓库列表

    List<Warehouse> getWarehouseList(int offset, int limit); // 获取分页仓库列表

    int getWarehouseCount(); // 获取仓库总数

    void addWarehouse(Warehouse warehouse); // 添加新的仓库记录

    void updateWarehouse(Warehouse warehouse); // 更新仓库记录

    Warehouse getWarehouseById(Long id); // 根据ID获取仓库记录

    void deleteWarehouse(Long id); // 删除仓库记录

    List<Warehouse> searchWarehouses(String keyword); // 搜索仓库记录

    // InboundOrder 入库单
    List<InboundOrder> getInboundOrderList(); // 获取入库单列表

    List<InboundOrder> getInboundOrderList(int offset, int limit); // 获取分页入库单列表

    int getInboundOrderCount(); // 获取入库单总数

    void addInboundOrder(InboundOrder inboundOrder); // 添加新的入库单记录

    void updateInboundOrder(InboundOrder inboundOrder); // 更新入库单记录

    InboundOrder getInboundOrderById(Long id); // 根据ID获取入库单记录

    void deleteInboundOrder(Long id); // 删除入库单记录

    List<InboundOrder> searchInboundOrders(String keyword); // 搜索入库单记录


    // OutboundOrder 出库单
    List<OutboundOrder> getOutboundOrderList(); // 获取出库单列表

    List<OutboundOrder> getOutboundOrderList(int offset, int limit); // 获取分页出库单列表

    int getOutboundOrderCount(); // 获取出库单总数

    void addOutboundOrder(OutboundOrder outboundOrder); // 添加新的出库单记录

    void updateOutboundOrder(OutboundOrder outboundOrder); // 更新出库单记录

    OutboundOrder getOutboundOrderById(Long id); // 根据ID获取出库单记录

    void deleteOutboundOrder(Long id); // 删除出库单记录

    List<OutboundOrder> searchOutboundOrders(String keyword); // 搜索出库单记录
}
