package com.wedding.controller.admin;

import com.wedding.common.BusinessException;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.WeddingKnowledge;
import com.wedding.service.WeddingKnowledgeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台-备婚知识库管理
 */
@Api(tags = "后台-备婚知识库管理")
@RestController
@RequestMapping("/api/admin/knowledge")
public class AdminKnowledgeController {

    @Autowired
    private WeddingKnowledgeService knowledgeService;

    @ApiOperation("知识库列表(分页)")
    @GetMapping("/list")
    public Result<PageResult<WeddingKnowledge>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(knowledgeService.adminPage(page, size, keyword));
    }

    @ApiOperation("知识库详情")
    @GetMapping("/{id}")
    public Result<WeddingKnowledge> detail(@PathVariable Long id) {
        return Result.ok(knowledgeService.getById(id));
    }

    @ApiOperation("新增知识库条目")
    @PostMapping
    public Result<Void> save(@RequestBody WeddingKnowledge k) {
        validate(k);
        k.setId(null);
        knowledgeService.save(k);
        return Result.ok();
    }

    @ApiOperation("编辑知识库条目")
    @PutMapping
    public Result<Void> update(@RequestBody WeddingKnowledge k) {
        if (k.getId() == null) {
            throw new BusinessException("条目ID不能为空");
        }
        validate(k);
        knowledgeService.updateById(k);
        return Result.ok();
    }

    @ApiOperation("删除知识库条目(软删除)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        knowledgeService.removeById(id);
        return Result.ok();
    }

    @ApiOperation("启用/禁用")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        knowledgeService.changeStatus(id, status);
        return Result.ok();
    }

    private void validate(WeddingKnowledge k) {
        if (k.getKeyword() == null || k.getKeyword().isBlank()) {
            throw new BusinessException("关键词不能为空");
        }
        if (k.getQuestion() == null || k.getQuestion().isBlank()) {
            throw new BusinessException("问题不能为空");
        }
        if (k.getAnswer() == null || k.getAnswer().isBlank()) {
            throw new BusinessException("答案不能为空");
        }
    }
}
