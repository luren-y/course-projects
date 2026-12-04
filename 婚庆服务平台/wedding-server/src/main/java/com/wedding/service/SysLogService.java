package com.wedding.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.wedding.common.PageResult;
import com.wedding.entity.SysLog;

/**
 * 操作审计日志服务
 */
public interface SysLogService extends IService<SysLog> {

    /** 记录日志 */
    void record(SysLog log);

    /** 分页查询 */
    PageResult<SysLog> pageList(long page, long size);
}
