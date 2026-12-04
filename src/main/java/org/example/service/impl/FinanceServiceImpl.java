
package org.example.service.impl;
import org.example.mapper.FinanceMapper;
import org.example.pojo.FinanceRecord;
import org.example.pojo.Budget;
import org.example.service.FinanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class FinanceServiceImpl implements FinanceService {

    @Autowired
    private FinanceMapper financeMapper;

    // FinanceRecord 相关实现
    @Override
    public boolean addFinanceRecord(FinanceRecord record) {
        try {
            return financeMapper.insertFinanceRecord(record) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<FinanceRecord> getAllFinanceRecords() {
        return financeMapper.findAllFinanceRecords();
    }

    @Override
    public FinanceRecord getFinanceRecordById(String id) {
        return financeMapper.findFinanceRecordById(id);
    }

    @Override
    public boolean updateFinanceRecord(FinanceRecord record) {
        try {
            return financeMapper.updateFinanceRecord(record) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteFinanceRecord(String id) {
        try {
            return financeMapper.deleteFinanceRecord(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<FinanceRecord> searchFinanceRecords(Map<String, Object> params) {
        return financeMapper.searchFinanceRecords(params);
    }

    // Budget 相关实现
    @Override
    public boolean addBudget(Budget budget) {
        try {
            return financeMapper.insertBudget(budget) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Budget> getAllBudgets() {
        return financeMapper.findAllBudgets();
    }

    @Override
public Budget getBudgetById(Integer id) {
    return financeMapper.findBudgetById(id);
}


    @Override
    public boolean updateBudget(Budget budget) {
        try {
            return financeMapper.updateBudget(budget) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteBudget(Integer id) {
        try {
            return financeMapper.deleteBudget(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
