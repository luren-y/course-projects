package com.wedding.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 分页返回结果
 *
 * @param <T> 记录类型
 */
@Data
public class PageResult<T> {

    /** 总记录数 */
    private Long total;

    /** 当前页数据 */
    private List<T> records;

    /** 当前页码 */
    private Long page;

    /** 每页条数 */
    private Long size;

    public PageResult() {
    }

    public PageResult(Long total, List<T> records, Long page, Long size) {
        this.total = total;
        this.records = records;
        this.page = page;
        this.size = size;
    }

    /**
     * 从 MyBatis-Plus 分页对象转换
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
    }

    /**
     * 空分页
     */
    public static <T> PageResult<T> empty(Long page, Long size) {
        return new PageResult<>(0L, Collections.emptyList(), page, size);
    }
}
