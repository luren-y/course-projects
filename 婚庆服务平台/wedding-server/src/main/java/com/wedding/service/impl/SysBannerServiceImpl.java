package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.entity.SysBanner;
import com.wedding.mapper.SysBannerMapper;
import com.wedding.service.SysBannerService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 轮播图服务实现
 */
@Service
public class SysBannerServiceImpl extends ServiceImpl<SysBannerMapper, SysBanner>
        implements SysBannerService {

    @Override
    public List<SysBanner> frontList() {
        LambdaQueryWrapper<SysBanner> qw = new LambdaQueryWrapper<>();
        qw.eq(SysBanner::getStatus, Constants.STATUS_ENABLED)
                .orderByAsc(SysBanner::getSort);
        return list(qw);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        SysBanner banner = getById(id);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setStatus(status);
        updateById(banner);
    }
}
