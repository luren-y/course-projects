package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingPackage;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.mapper.WeddingPackageMapper;
import com.wedding.service.WeddingPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 婚庆套餐服务实现
 */
@Service
public class WeddingPackageServiceImpl extends ServiceImpl<WeddingPackageMapper, WeddingPackage>
        implements WeddingPackageService {

    @Autowired
    private WeddingBookMapper bookMapper;

    @Override
    public PageResult<WeddingPackage> frontPage(long page, long size, String keyword) {
        LambdaQueryWrapper<WeddingPackage> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED);
        if (StrUtil.isNotBlank(keyword)) {
            qw.like(WeddingPackage::getName, keyword);
        }
        qw.orderByDesc(WeddingPackage::getHot);
        return PageResult.of(page(new Page<>(page, size), qw));
    }

    @Override
    public WeddingPackage frontDetail(Long id) {
        WeddingPackage pkg = getById(id);
        if (pkg == null || pkg.getStatus() == Constants.STATUS_DISABLED) {
            throw new BusinessException("套餐不存在或已下架");
        }
        pkg.setViewCount(pkg.getViewCount() == null ? 1 : pkg.getViewCount() + 1);
        updateById(pkg);
        return pkg;
    }

    @Override
    public List<WeddingPackage> hotTop(int n) {
        LambdaQueryWrapper<WeddingPackage> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED)
                .orderByDesc(WeddingPackage::getHot)
                .last("limit " + Math.max(n, 0));
        return list(qw);
    }

    @Override
    public PageResult<WeddingPackage> adminPage(long page, long size, String keyword) {
        LambdaQueryWrapper<WeddingPackage> qw = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            qw.like(WeddingPackage::getName, keyword);
        }
        qw.orderByDesc(WeddingPackage::getCreateTime);
        return PageResult.of(page(new Page<>(page, size), qw));
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        WeddingPackage pkg = getById(id);
        if (pkg == null) {
            throw new BusinessException("套餐不存在");
        }
        pkg.setStatus(status);
        updateById(pkg);
    }

    @Override
    public void refreshHot() {
        List<WeddingPackage> all = list(new LambdaQueryWrapper<WeddingPackage>()
                .eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED));
        for (WeddingPackage pkg : all) {
            Long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                    .eq(WeddingBook::getPackageId, pkg.getId())
                    .ne(WeddingBook::getStatus, Constants.BOOK_STATUS_CANCELED));
            int hot = (int) Math.round((pkg.getViewCount() == null ? 0 : pkg.getViewCount()) * 0.4 + bookCount * 0.6);
            pkg.setHot(hot);
            updateById(pkg);
        }
    }

    @Override
    public List<WeddingPackage> filterCandidates(BigDecimal budget, Integer guestCount) {
        LambdaQueryWrapper<WeddingPackage> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingPackage::getStatus, Constants.STATUS_ENABLED);
        if (guestCount != null) {
            // 人数粗筛:套餐最大容纳人数不低于宾客人数的一半,给AI保留足够候选
            qw.and(w -> w.isNull(WeddingPackage::getMaxGuests)
                    .or()
                    .ge(WeddingPackage::getMaxGuests, guestCount * 0.5));
        }
        qw.orderByDesc(WeddingPackage::getHot);
        return list(qw);
    }
}
