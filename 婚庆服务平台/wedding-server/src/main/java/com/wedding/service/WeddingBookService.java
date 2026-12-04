package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.dto.BookDTO;
import com.wedding.entity.WeddingBook;
import com.wedding.vo.BookVO;

import java.util.List;
import java.util.Map;

/**
 * 预约订单服务
 */
public interface WeddingBookService extends IService<WeddingBook> {

    /** 提交预约(校验未来日期/重复预约) */
    void submit(Long userId, BookDTO dto);

    /** 我的预约(分页) */
    PageResult<BookVO> myBooks(Long userId, long page, long size);

    /** 取消预约(仅待处理) */
    void cancel(Long userId, Long id);

    /** 后台全部订单分页 */
    PageResult<BookVO> adminPage(long page, long size, Integer status, String keyword);

    /** 订单详情 */
    BookVO detail(Long id);

    /** 修改状态(待处理→已联系→已完成) */
    void changeStatus(Long id, Integer status);

    /** 今日新增预约数 */
    long countToday();

    /** 近7天预约趋势 */
    List<Map<String, Object>> trend7();
}
