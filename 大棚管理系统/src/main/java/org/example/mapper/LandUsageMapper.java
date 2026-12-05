package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.pojo.LandUsage;

import java.util.List;

public interface LandUsageMapper {
    // 根据耕地ID查询土地使用记录
    List<LandUsage> findByFarmlandId(@Param("farmlandId") Long farmlandId);

    // 根据ID查询土地使用记录
    LandUsage findById(@Param("id") Long id);

    // 新增土地使用记录
    int insert(LandUsage landUsage);

    // 更新土地使用记录
    int update(LandUsage landUsage);

    // 删除土地使用记录（逻辑删除）
    int deleteById(@Param("id") Long id);
}
