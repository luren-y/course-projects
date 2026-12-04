package com.wedding.controller.front;

import cn.dev33.satoken.stp.StpUtil;
import com.wedding.common.PageResult;
import com.wedding.common.Result;
import com.wedding.dto.BookDTO;
import com.wedding.service.WeddingBookService;
import com.wedding.vo.BookVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 前台-预约订单模块
 */
@Api(tags = "前台-预约订单模块")
@RestController
@RequestMapping("/api/front/book")
public class FrontBookController {

    @Autowired
    private WeddingBookService bookService;

    @ApiOperation("提交预约")
    @PostMapping
    public Result<Void> submit(@RequestBody @Valid BookDTO dto) {
        bookService.submit(StpUtil.getLoginIdAsLong(), dto);
        return Result.ok();
    }

    @ApiOperation("我的预约(分页)")
    @GetMapping("/list")
    public Result<PageResult<BookVO>> myBooks(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(bookService.myBooks(StpUtil.getLoginIdAsLong(), page, size));
    }

    @ApiOperation("取消预约(仅待处理)")
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        bookService.cancel(StpUtil.getLoginIdAsLong(), id);
        return Result.ok();
    }
}
