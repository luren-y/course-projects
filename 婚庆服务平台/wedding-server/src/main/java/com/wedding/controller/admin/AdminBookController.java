package com.wedding.controller.admin;

import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.service.WeddingBookService;
import com.wedding.vo.BookVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 后台-预约订单管理
 */
@Api(tags = "后台-预约订单管理")
@RestController
@RequestMapping("/api/admin/book")
public class AdminBookController {

    @Autowired
    private WeddingBookService bookService;

    @ApiOperation("订单列表(分页+状态筛选)")
    @GetMapping("/list")
    public Result<PageResult<BookVO>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.ok(bookService.adminPage(page, size, status, keyword));
    }

    @ApiOperation("订单详情")
    @GetMapping("/{id}")
    public Result<BookVO> detail(@PathVariable Long id) {
        return Result.ok(bookService.detail(id));
    }

    @ApiOperation("修改订单状态(待处理→已联系→已完成)")
    @PutMapping("/status/{id}")
    public Result<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        bookService.changeStatus(id, status);
        return Result.ok();
    }

    @ApiOperation("删除订单(软删除)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookService.removeById(id);
        return Result.ok();
    }
}
