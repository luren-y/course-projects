package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingCase;
import com.wedding.mapper.WeddingCaseMapper;
import com.wedding.service.WeddingCaseService;
import org.springframework.stereotype.Service;

/**
 * 婚礼案例服务实现
 */
@Service
public class WeddingCaseServiceImpl extends ServiceImpl<WeddingCaseMapper, WeddingCase>
        implements WeddingCaseService {

    @Override
    public PageResult<WeddingCase> frontPage(long page, long size) {
        LambdaQueryWrapper<WeddingCase> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingCase::getStatus, Constants.STATUS_ENABLED)
                .orderByDesc(WeddingCase::getCreateTime);
        return PageResult.of(page(new Page<>(page, size), qw));
    }

    @Override
    public PageResult<WeddingCase> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<WeddingCase> qw = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            qw.like(WeddingCase::getTitle, keyword);
        }
        qw.orderByDesc(WeddingCase::getCreateTime);
        return PageResult.of(page(new Page<>(page, size), qw));
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        WeddingCase c = getById(id);
        if (c == null) {
            throw new BusinessException("案例不存在");
        }
        c.setStatus(status);
        updateById(c);
    }
}
