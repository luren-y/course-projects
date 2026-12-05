package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.pojo.*;

import java.util.List;

public interface InventoryMapper {
    //库存预警
    int countWarningInventories();
    //inventory 库存管理
    List<Inventory> selectAll();
    int countAll();
    void insert(Inventory inventory);
    void update(Inventory inventory);
    Inventory selectById(Long id);
    void deleteById(Long id);
    List<Inventory> searchByKeyword(@Param("keyword") String keyword);
    Material getMaterialByNo(@Param("materialNo") String materialNo);
    Warehouse getWarehouseByNo(@Param("warehouseNo") String warehouseNo);

    //Material 物资管理
    List<Material> selectAllMaterials();
    int countMaterials();
    void insertMaterial(Material material);
    void updateMaterial(Material material);
    Material selectMaterialById(Long id);
    void deleteMaterialById(Long id);
    List<Material> searchMaterialsByKeyword(@Param("keyword") String keyword);

    //MaterialCategory 物资分类
    List<MaterialCategory> selectAllCategories();
    int countCategories();
    void insertCategory(MaterialCategory category);
    void updateCategory(MaterialCategory category);
    MaterialCategory selectCategoryById(Long id);
    void deleteCategoryById(Long id);
    List<MaterialCategory> searchCategoriesByKeyword(@Param("keyword") String keyword);

    //Warehouse 仓库管理
    List<Warehouse> selectAllWarehouses();
    int countWarehouses();
    void insertWarehouse(Warehouse warehouse);
    void updateWarehouse(Warehouse warehouse);
    Warehouse selectWarehouseById(Long id);
    void deleteWarehouseById(Long id);
    List<Warehouse> searchWarehousesByKeyword(@Param("keyword") String keyword);

    //InboundOrder 入库单
    List<InboundOrder> selectAllInbounds();
    int countInbounds();
    void insertInbound(InboundOrder inboundOrder);
    void updateInbound(InboundOrder inboundOrder);
    InboundOrder selectInboundById(Long id);
    void deleteInboundById(Long id);
    List<InboundOrder> searchInboundsByKeyword(@Param("keyword") String keyword);

    //OutboundOrder 出库单
    List<OutboundOrder> selectAllOutbounds();
    int countOutbounds();
    void insertOutbound(OutboundOrder outboundOrder);
    void updateOutbound(OutboundOrder outboundOrder);
    OutboundOrder selectOutboundById(Long id);
    void deleteOutboundById(Long id);
    List<OutboundOrder> searchOutboundsByKeyword(@Param("keyword") String keyword);
}
