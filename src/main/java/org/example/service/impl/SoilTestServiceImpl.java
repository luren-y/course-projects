package org.example.service.impl;


import org.example.mapper.SoilTestMapper;
import org.example.pojo.SoilTest;
import org.example.service.SoilTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SoilTestServiceImpl implements SoilTestService {

    @Autowired
    private SoilTestMapper soilTestMapper;

    @Override
    public List<SoilTest> findByFarmlandId(Long farmlandId) {
        return soilTestMapper.findByFarmlandId(farmlandId);
    }

    @Override
    public SoilTest findById(Long id) {
        return soilTestMapper.findById(id);
    }

    @Override
    public int insert(SoilTest soilTest) {
        return soilTestMapper.insert(soilTest);
    }

    @Override
    public int update(SoilTest soilTest) {
        return soilTestMapper.update(soilTest);
    }

    @Override
    public int deleteById(Long id) {
        return soilTestMapper.deleteById(id);
    }
}