package org.example.service;

import org.example.pojo.SoilTest;

import java.util.List;

public interface SoilTestService {
    List<SoilTest> findByFarmlandId(Long farmlandId);

    SoilTest findById(Long id);

    int insert(SoilTest soilTest);

    int update(SoilTest soilTest);

    int deleteById(Long id);
}