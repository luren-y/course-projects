
package org.example.service.impl;

import org.example.pojo.FinanceRecord;
import org.example.pojo.Budget;

import java.util.List;
import java.util.Map;

public interface FinanceService {
    // FinanceRecord 相关服务
    boolean addFinanceRecord(FinanceRecord record);

    List<FinanceRecord> getAllFinanceRecords();

    FinanceRecord getFinanceRecordById(String id);

    boolean updateFinanceRecord(FinanceRecord record);

    boolean deleteFinanceRecord(String id);

    List<FinanceRecord> searchFinanceRecords(Map<String, Object> params);

    // Budget 相关服务
    boolean addBudget(Budget budget);

    List<Budget> getAllBudgets();

    Budget getBudgetById(Integer id);

    boolean updateBudget(Budget budget);

    boolean deleteBudget(Integer id);
}
