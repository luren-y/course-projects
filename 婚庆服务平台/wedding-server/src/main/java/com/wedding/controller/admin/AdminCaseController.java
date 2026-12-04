package com.wedding.controller.admin;

import com.wedding.common.BusinessException;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.WeddingCase;
import com.wedding.service.WeddingCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台-婚礼案例管理
 */
@Api(tags = "后台-婚礼案例管理")
@RestController
@RequestMapping("/api/admin/case")
public class AdminCaseController {

    @Autowired
    private WeddingCaseService caseService;

    @ApiOperation("案例列表(分页,含未发布)")
    @GetMapping("/list")
    public Result<PageResult<WeddingCase>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(caseService.adminPage(page, size, keyword));
    }

    @ApiOperation("案例详情")
    @GetMapping("/{id}")
    public Result<WeddingCase> detail(@PathVariable Long id) {
        return Result.ok(caseService.getById(id));
    }

    @ApiOperation("新增案例")
    @PostMapping
    public Result<Void> save(@RequestBody WeddingCase c) {
        if (c.getTitle() == null || c.getTitle().isBlank()) {
            throw new BusinessException("案例主题不能为空");
        }
        c.setId(null);
        caseService.save(c);
        return Result.ok();
    }

    @ApiOperation("编辑案例")
    @PutMapping
    public Result<Void> update(@RequestBody WeddingCase c) {
        if (c.getId() == null) {
            throw new BusinessException("案例ID不能为空");
        }
        if (c.getTitle() == null || c.getTitle().isBlank()) {
            throw new BusinessException("案例主题不能为空");
        }
        caseService.updateById(c);
        return Result.ok();
    }

    @ApiOperation("删除案例(软删除)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        caseService.removeById(id);
        return Result.ok();
    }

    @ApiOperation("发布/取消发布")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        caseService.changeStatus(id, status);
        return Result.ok();
    }
}
