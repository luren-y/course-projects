package org.example.service.impl;

import org.example.mapper.FarmlandMapper;
import org.example.pojo.Farmland;
import org.example.service.FarmlandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FarmlandServiceImpl implements FarmlandService {
    @Autowired
    private FarmlandMapper farmlandMapper;

    @Override
    public List<Farmland> getAllFarmland() {
        return farmlandMapper.findAll();
    }

    @Override
    public Farmland findByFarmlandNo(String farmlandNo) {
        return farmlandMapper.findByFarmlandNo(farmlandNo);
    }

    @Override
    public Farmland findByName(String name) {
        return farmlandMapper.findByName(name);
    }

    @Override
    public int insert(Farmland farmland) {
        // 检查是否已存在相同编号的耕地
        Farmland existing = farmlandMapper.findByFarmlandNo(farmland.getFarmlandNo());
        if (existing != null) {
            return -1; // 编号已存在
        }
        return farmlandMapper.insert(farmland);
    }

    @Override
    public int update(Farmland farmland) {
        if (farmland == null || farmland.getId() == null) {
            throw new IllegalArgumentException("耕地信息或ID不能为空");
        }
        return farmlandMapper.update(farmland);
    }

    @Override
    public int deleteById(Long id) {
        return farmlandMapper.deleteById(id);
    }

    @Override
    public int countActive(Integer status) {
        return farmlandMapper.countActive(status);
    }

    @Override
    public Farmland findById(Long id) {
        return farmlandMapper.findById(id);
    }
}
