package com.wedding.controller.admin;

import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.entity.WeddingPackage;
import com.wedding.service.PackageRagService;
import com.wedding.service.WeddingPackageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 后台-婚庆套餐管理
 */
@Api(tags = "后台-婚庆套餐管理")
@RestController
@RequestMapping("/api/admin/package")
public class AdminPackageController {

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private PackageRagService packageRagService;

    @ApiOperation("套餐列表(分页,含下架)")
    @GetMapping("/list")
    public Result<PageResult<WeddingPackage>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return Result.ok(packageService.adminPage(page, size, keyword));
    }

    @ApiOperation("套餐详情")
    @GetMapping("/{id}")
    public Result<WeddingPackage> detail(@PathVariable Long id) {
        return Result.ok(packageService.getById(id));
    }

    @ApiOperation("新增套餐(上架则自动加入RAG检索库)")
    @PostMapping
    public Result<Void> save(@RequestBody WeddingPackage pkg) {
        validate(pkg);
        pkg.setId(null);
        pkg.setViewCount(pkg.getViewCount() == null ? 0 : pkg.getViewCount());
        pkg.setHot(pkg.getHot() == null ? 0 : pkg.getHot());
        packageService.save(pkg);
        if (pkg.getStatus() == null || pkg.getStatus() == Constants.STATUS_ENABLED) {
            packageRagService.syncPackage(pkg);
        }
        return Result.ok();
    }

    @ApiOperation("编辑套餐(内容变更后同步RAG条目)")
    @PutMapping
    public Result<Void> update(@RequestBody WeddingPackage pkg) {
        if (pkg.getId() == null) {
            throw new BusinessException("套餐ID不能为空");
        }
        validate(pkg);
        packageService.updateById(pkg);
        if (pkg.getStatus() != null && pkg.getStatus() == Constants.STATUS_ENABLED) {
            packageRagService.syncPackage(packageService.getById(pkg.getId()));
        } else {
            packageRagService.disablePackage(pkg.getId());
        }
        return Result.ok();
    }

    @ApiOperation("删除套餐(软删除,同步禁用RAG条目)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        packageRagService.disablePackage(id);
        packageService.removeById(id);
        return Result.ok();
    }

    @ApiOperation("上下架(上架自动加入RAG,下架自动禁用)")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        packageService.changeStatus(id, status);
        if (status != null && status == Constants.STATUS_ENABLED) {
            packageRagService.syncPackage(packageService.getById(id));
        } else {
            packageRagService.disablePackage(id);
        }
        return Result.ok();
    }

    private void validate(WeddingPackage pkg) {
        if (pkg.getName() == null || pkg.getName().isBlank()) {
            throw new BusinessException("套餐名称不能为空");
        }
        if (pkg.getPrice() == null || pkg.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("套餐价格必须大于0");
        }
    }
}
