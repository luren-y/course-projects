package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.PageResult;
import com.wedding.entity.SysLog;
import com.wedding.mapper.SysLogMapper;
import com.wedding.service.SysLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 操作审计日志服务实现
 */
@Service
public class SysLogServiceImpl extends ServiceImpl<SysLogMapper, SysLog> implements SysLogService {

    @Async
    @Override
    public void record(SysLog log) {
        save(log);
    }

    @Override
    public PageResult<SysLog> pageList(long page, long size) {
        LambdaQueryWrapper<SysLog> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(SysLog::getCreateTime);
        return PageResult.of(page(new Page<>(page, size), qw));
    }
}
