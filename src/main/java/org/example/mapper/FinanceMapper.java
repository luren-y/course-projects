package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.pojo.FinanceRecord;
import org.example.pojo.Budget;

import java.util.List;
import java.util.Map;

public interface FinanceMapper {
    // FinanceRecord 相关操作
    int insertFinanceRecord(FinanceRecord record);

    List<FinanceRecord> findAllFinanceRecords();


    FinanceRecord findFinanceRecordById(String id);


    int updateFinanceRecord(FinanceRecord record);


    int deleteFinanceRecord(String id);

    List<FinanceRecord> searchFinanceRecords(Map<String, Object> params);

    // Budget 相关操作

    int insertBudget(Budget budget);

    List<Budget> findAllBudgets();


    Budget findBudgetById(Integer id);

    int updateBudget(Budget budget);

    int deleteBudget(Integer id);
}
