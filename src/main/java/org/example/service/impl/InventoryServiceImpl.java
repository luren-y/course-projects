package org.example.service.impl;

import org.example.mapper.InventoryMapper;
import org.example.pojo.*;
import org.example.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {


    // Inventory 相关实现
    @Autowired
    private InventoryMapper inventoryMapper;

    //获取预警库存
    @Override
    public int getWarningInventoryCount() {
        return inventoryMapper.countWarningInventories();
    }

    @Override
    public List<Inventory> getInventoryList() {
        return inventoryMapper.selectAll();
    }

    @Override
    public List<Inventory> getInventoryList(int offset, int limit) {
        return null;
    }

    @Override
    public int getInventoryCount() {
        return inventoryMapper.countAll();
    }

    @Override
    public void addInventory(Inventory inventory) {
        // 计算总价值
        if (inventory.getQuantity() != null && inventory.getCostPrice() != null) {
            inventory.setTotalValue(
                    inventory.getCostPrice().multiply(
                            new java.math.BigDecimal(inventory.getQuantity())
                    )
            );
        }
        inventoryMapper.insert(inventory);
    }

    @Override
    public void updateInventory(Inventory inventory) {
        // 计算总价值
        if (inventory.getQuantity() != null && inventory.getCostPrice() != null) {
            inventory.setTotalValue(
                    inventory.getCostPrice().multiply(
                            new java.math.BigDecimal(inventory.getQuantity())
                    )
            );
        }
        inventoryMapper.update(inventory);
    }

    @Override
    public Inventory getInventoryById(Long id) {
        return inventoryMapper.selectById(id);
    }

    @Override
    public void deleteInventory(Long id) {
        inventoryMapper.deleteById(id);
    }

    @Override
    public List<Inventory> searchInventories(String keyword) {
        return inventoryMapper.searchByKeyword(keyword);
    }

    @Override
    public Material getMaterialByNo(String materialNo) {
        return inventoryMapper.getMaterialByNo(materialNo);
    }

    @Override
    public Warehouse getWarehouseByNo(String warehouseNo) {
        return inventoryMapper.getWarehouseByNo(warehouseNo);
    }

    // Material 相关实现
    @Override
    public List<Material> getMaterialList() {
        return inventoryMapper.selectAllMaterials();
    }

    @Override
    public List<Material> getMaterialList(int offset, int limit) {
        return null;
    }

    @Override
    public int getMaterialCount() {
        return inventoryMapper.countMaterials();
    }

    @Override
    public void addMaterial(Material material) {
        inventoryMapper.insertMaterial(material);
    }

    @Override
    public void updateMaterial(Material material) {
        inventoryMapper.updateMaterial(material);
    }

    @Override
    public Material getMaterialById(Long id) {
        return inventoryMapper.selectMaterialById(id);
    }

    @Override
    public void deleteMaterial(Long id) {
        inventoryMapper.deleteMaterialById(id);
    }

    @Override
    public List<Material> searchMaterials(String keyword) {
        return inventoryMapper.searchMaterialsByKeyword(keyword);
    }

    // MaterialCategory 相关实现
    @Override
    public List<MaterialCategory> getCategoryList() {
        return inventoryMapper.selectAllCategories();
    }

    @Override
    public List<MaterialCategory> getCategoryList(int offset, int limit) {
        return null;
    }

    @Override
    public int getCategoryCount() {
        return inventoryMapper.countCategories();
    }

    @Override
    public void addCategory(MaterialCategory category) {
        inventoryMapper.insertCategory(category);
    }

    @Override
    public void updateCategory(MaterialCategory category) {
        inventoryMapper.updateCategory(category);
    }

    @Override
    public MaterialCategory getCategoryById(Long id) {
        return inventoryMapper.selectCategoryById(id);
    }

    @Override
    public void deleteCategory(Long id) {
        inventoryMapper.deleteCategoryById(id);
    }

    @Override
    public List<MaterialCategory> searchCategories(String keyword) {
        return inventoryMapper.searchCategoriesByKeyword(keyword);
    }

    // Warehouse 相关实现
    @Override
    public List<Warehouse> getWarehouseList() {
        return inventoryMapper.selectAllWarehouses();
    }

    @Override
    public List<Warehouse> getWarehouseList(int offset, int limit) {
        return null;
    }

    @Override
    public int getWarehouseCount() {
        return inventoryMapper.countWarehouses();
    }

    @Override
    public void addWarehouse(Warehouse warehouse) {
        inventoryMapper.insertWarehouse(warehouse);
    }

    @Override
    public void updateWarehouse(Warehouse warehouse) {
        inventoryMapper.updateWarehouse(warehouse);
    }

    @Override
    public Warehouse getWarehouseById(Long id) {
        return inventoryMapper.selectWarehouseById(id);
    }

    @Override
    public void deleteWarehouse(Long id) {
        inventoryMapper.deleteWarehouseById(id);
    }

    @Override
    public List<Warehouse> searchWarehouses(String keyword) {
        return inventoryMapper.searchWarehousesByKeyword(keyword);
    }

    // InboundOrder 相关实现
    @Override
    public List<InboundOrder> getInboundOrderList() {
        return inventoryMapper.selectAllInbounds();
    }

    @Override
    public List<InboundOrder> getInboundOrderList(int offset, int limit) {
        return null;
    }

    @Override
    public int getInboundOrderCount() {
        return inventoryMapper.countInbounds();
    }

    @Override
    public void addInboundOrder(InboundOrder inboundOrder) {
        inventoryMapper.insertInbound(inboundOrder);
    }

    @Override
    public void updateInboundOrder(InboundOrder inboundOrder) {
        inventoryMapper.updateInbound(inboundOrder);
    }

    @Override
    public InboundOrder getInboundOrderById(Long id) {
        return inventoryMapper.selectInboundById(id);
    }

    @Override
    public void deleteInboundOrder(Long id) {
        inventoryMapper.deleteInboundById(id);
    }

    @Override
    public List<InboundOrder> searchInboundOrders(String keyword) {
        return inventoryMapper.searchInboundsByKeyword(keyword);
    }

    // OutboundOrder 相关实现
    @Override
    public List<OutboundOrder> getOutboundOrderList() {
        return inventoryMapper.selectAllOutbounds();
    }

    @Override
    public List<OutboundOrder> getOutboundOrderList(int offset, int limit) {
        return null;
    }

    @Override
    public int getOutboundOrderCount() {
        return inventoryMapper.countOutbounds();
    }

    @Override
    public void addOutboundOrder(OutboundOrder outboundOrder) {
        inventoryMapper.insertOutbound(outboundOrder);
    }

    @Override
    public void updateOutboundOrder(OutboundOrder outboundOrder) {
        inventoryMapper.updateOutbound(outboundOrder);
    }

    @Override
    public OutboundOrder getOutboundOrderById(Long id) {
        return inventoryMapper.selectOutboundById(id);
    }

    @Override
    public void deleteOutboundOrder(Long id) {
        inventoryMapper.deleteOutboundById(id);
    }

    @Override
    public List<OutboundOrder> searchOutboundOrders(String keyword) {
        return inventoryMapper.searchOutboundsByKeyword(keyword);
    }
}
