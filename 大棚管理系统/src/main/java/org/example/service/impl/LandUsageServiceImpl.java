package org.example.service.impl;

import org.example.mapper.LandUsageMapper;
import org.example.pojo.LandUsage;
import org.example.service.LandUsageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LandUsageServiceImpl implements LandUsageService {

    @Autowired
    private LandUsageMapper landUsageMapper;

    @Override
    public List<LandUsage> findByFarmlandId(Long farmlandId) {
        return landUsageMapper.findByFarmlandId(farmlandId);
    }

    @Override
    public LandUsage findById(Long id) {
        return landUsageMapper.findById(id);
    }

    @Override
    public int insert(LandUsage landUsage) {
        return landUsageMapper.insert(landUsage);
    }

    @Override
    public int update(LandUsage landUsage) {
        return landUsageMapper.update(landUsage);
    }

    @Override
    public int deleteById(Long id) {
        return landUsageMapper.deleteById(id);
    }
}