package org.example.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.pojo.Farmland;

import java.util.List;

public interface FarmlandMapper {
    // 获取所有耕地信息
    List<Farmland> findAll();

    // 根据ID查询耕地信息
    Farmland findById(@Param("id") Long id);

    // 根据编号查询耕地信息
    Farmland findByFarmlandNo(@Param("farmlandNo") String farmlandNo);

    // 根据名称查询耕地信息
    Farmland findByName(@Param("name") String name);

    // 新增耕地信息
    int insert(Farmland farmland);

    // 更新耕地信息
    int update(Farmland farmland);

    // 删除耕地信息（逻辑删除）
    int deleteById(@Param("id") Long id);

    // 统计有效耕地数量
    int countActive(@Param("status") Integer status);

}
