package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.pojo.SoilTest;

import java.util.List;

public interface SoilTestMapper {
    // 根据耕地ID查询土壤检测记录
    List<SoilTest> findByFarmlandId(@Param("farmlandId") Long farmlandId);

    // 根据ID查询土壤检测记录
    SoilTest findById(@Param("id") Long id);

    // 新增土壤检测记录
    int insert(SoilTest soilTest);

    // 更新土壤检测记录
    int update(SoilTest soilTest);

    // 删除土壤检测记录
    int deleteById(@Param("id") Long id);
}
