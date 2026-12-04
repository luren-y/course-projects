package org.example.service;

import org.example.pojo.Farmland;

import java.util.List;

public interface FarmlandService {
    // 获取所有耕地信息
    List<Farmland> getAllFarmland();

    // 根据编号查询耕地信息
    Farmland findByFarmlandNo(String farmlandNo);

    // 根据名称查询耕地信息
    Farmland findByName(String name);

    // 添加耕地信息
    int insert(Farmland farmland);

    // 更新耕地信息
    int update(Farmland farmland);

    // 删除耕地信息
    int deleteById(Long id);

    // 统计有效耕地数量
    int countActive(Integer status);

    // 根据ID查询耕地信息
    Farmland findById(Long id);
}
