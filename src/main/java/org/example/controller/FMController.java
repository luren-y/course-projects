
package org.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.pojo.FinanceRecord;
import org.example.pojo.Budget;
import org.example.service.FinanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/fm")
public class FMController {

    @Autowired
    private FinanceService financeService;

    @RequestMapping("/fm.do")
    public String fm() {
        return "FM";
    }

    // 获取所有财务记录
    @ResponseBody
    @RequestMapping(value = "/finances", method = RequestMethod.GET)
    public void getAllFinances(HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        List<FinanceRecord> finances = financeService.getAllFinanceRecords();
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), finances);
    }

    // 添加财务记录
    @ResponseBody
    @RequestMapping(value = "/finances", method = RequestMethod.POST)
    public void addFinance(@RequestBody FinanceRecord record, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        if (financeService.addFinanceRecord(record)) {
            result.put("success", true);
            result.put("message", "添加成功");
        } else {
            result.put("success", false);
            result.put("message", "添加失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    // 更新财务记录
    @ResponseBody
    @RequestMapping(value = "/finances/{id}", method = RequestMethod.PUT)
    public void updateFinance(@PathVariable String id, @RequestBody FinanceRecord record, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        record.setId(id);
        Map<String, Object> result = new HashMap<>();
        if (financeService.updateFinanceRecord(record)) {
            result.put("success", true);
            result.put("message", "更新成功");
        } else {
            result.put("success", false);
            result.put("message", "更新失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    // 删除财务记录
    @ResponseBody
    @RequestMapping(value = "/finances/{id}", method = RequestMethod.DELETE)
    public void deleteFinance(@PathVariable String id, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        if (financeService.deleteFinanceRecord(id)) {
            result.put("success", true);
            result.put("message", "删除成功");
        } else {
            result.put("success", false);
            result.put("message", "删除失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    // 搜索财务记录
    @ResponseBody
    @RequestMapping(value = "/finances/search", method = RequestMethod.GET)
    public void searchFinances(@RequestParam Map<String, Object> params, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        List<FinanceRecord> finances = financeService.searchFinanceRecords(params);
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), finances);
    }

    // 获取所有预算
    @ResponseBody
    @RequestMapping(value = "/budgets", method = RequestMethod.GET)
    public void getAllBudgets(HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        List<Budget> budgets = financeService.getAllBudgets();
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), budgets);
    }

    // 添加预算
    @ResponseBody
    @RequestMapping(value = "/budgets", method = RequestMethod.POST)
    public void addBudget(@RequestBody Budget budget, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        if (financeService.addBudget(budget)) {
            result.put("success", true);
            result.put("message", "添加成功");
        } else {
            result.put("success", false);
            result.put("message", "添加失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    // 更新预算
    @ResponseBody
    @RequestMapping(value = "/budgets/{id}", method = RequestMethod.PUT)
    public void updateBudget(@PathVariable Integer id, @RequestBody Budget budget, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        budget.setId(id);
        Map<String, Object> result = new HashMap<>();
        if (financeService.updateBudget(budget)) {
            result.put("success", true);
            result.put("message", "更新成功");
        } else {
            result.put("success", false);
            result.put("message", "更新失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    // 删除预算
    @ResponseBody
    @RequestMapping(value = "/budgets/{id}", method = RequestMethod.DELETE)
    public void deleteBudget(@PathVariable Integer id, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        Map<String, Object> result = new HashMap<>();
        if (financeService.deleteBudget(id)) {
            result.put("success", true);
            result.put("message", "删除成功");
        } else {
            result.put("success", false);
            result.put("message", "删除失败");
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(response.getWriter(), result);
    }

    @ResponseBody
    @RequestMapping(value = "/budgets/{id}", method = RequestMethod.GET)
    public Budget getBudgetById(@PathVariable Integer id) {
        return financeService.getBudgetById(id);
    }

    @ResponseBody
    @RequestMapping(value = "/finances/{id}", method = RequestMethod.GET)
    public FinanceRecord getFinanceById(@PathVariable String id) {
        return financeService.getFinanceRecordById(id);
    }


}
