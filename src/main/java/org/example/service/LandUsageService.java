package org.example.service;

import org.example.pojo.LandUsage;

import java.util.List;

public interface LandUsageService {
    List<LandUsage> findByFarmlandId(Long farmlandId);

    LandUsage findById(Long id);

    int insert(LandUsage landUsage);

    int update(LandUsage landUsage);

    int deleteById(Long id);
}