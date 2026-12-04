package com.wedding.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.entity.WeddingCase;
import com.wedding.entity.WeddingCollect;
import com.wedding.entity.WeddingPackage;
import com.wedding.mapper.WeddingCollectMapper;
import com.wedding.service.WeddingCaseService;
import com.wedding.service.WeddingCollectService;
import com.wedding.service.WeddingPackageService;
import com.wedding.vo.CollectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现
 */
@Service
public class WeddingCollectServiceImpl extends ServiceImpl<WeddingCollectMapper, WeddingCollect>
        implements WeddingCollectService {

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private WeddingCaseService caseService;

    @Override
    public void collect(Long userId, Integer collectType, Long targetId) {
        // 校验目标存在
        if (collectType == Constants.COLLECT_TYPE_PACKAGE) {
            WeddingPackage pkg = packageService.getById(targetId);
            if (pkg == null) {
                throw new BusinessException("套餐不存在");
            }
        } else if (collectType == Constants.COLLECT_TYPE_CASE) {
            WeddingCase c = caseService.getById(targetId);
            if (c == null) {
                throw new BusinessException("案例不存在");
            }
        } else {
            throw new BusinessException("非法的收藏类型");
        }
        if (isCollected(userId, collectType, targetId)) {
            throw new BusinessException("请勿重复收藏");
        }
        WeddingCollect collect = new WeddingCollect();
        collect.setUserId(userId);
        collect.setCollectType(collectType);
        collect.setTargetId(targetId);
        save(collect);
    }

    @Override
    public void uncollect(Long userId, Integer collectType, Long targetId) {
        remove(new LambdaQueryWrapper<WeddingCollect>()
                .eq(WeddingCollect::getUserId, userId)
                .eq(WeddingCollect::getCollectType, collectType)
                .eq(WeddingCollect::getTargetId, targetId));
    }

    @Override
    public PageResult<CollectVO> myCollects(Long userId, Integer collectType, long page, long size) {
        LambdaQueryWrapper<WeddingCollect> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingCollect::getUserId, userId);
        if (collectType != null) {
            qw.eq(WeddingCollect::getCollectType, collectType);
        }
        qw.orderByDesc(WeddingCollect::getCreateTime);
        Page<WeddingCollect> p = page(new Page<>(page, size), qw);
        List<CollectVO> vos = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos, p.getCurrent(), p.getSize());
    }

    @Override
    public boolean isCollected(Long userId, Integer collectType, Long targetId) {
        return count(new LambdaQueryWrapper<WeddingCollect>()
                .eq(WeddingCollect::getUserId, userId)
                .eq(WeddingCollect::getCollectType, collectType)
                .eq(WeddingCollect::getTargetId, targetId)) > 0;
    }

    private CollectVO toVO(WeddingCollect c) {
        CollectVO vo = new CollectVO();
        vo.setId(c.getId());
        vo.setCollectType(c.getCollectType());
        vo.setTargetId(c.getTargetId());
        vo.setCreateTime(c.getCreateTime());
        if (c.getCollectType() == Constants.COLLECT_TYPE_PACKAGE) {
            WeddingPackage pkg = packageService.getById(c.getTargetId());
            if (pkg != null) {
                vo.setTargetName(pkg.getName());
                vo.setTargetCover(pkg.getCover());
                vo.setTargetPrice(pkg.getPrice());
                vo.setTargetStatus(pkg.getStatus());
            }
        } else if (c.getCollectType() == Constants.COLLECT_TYPE_CASE) {
            WeddingCase cs = caseService.getById(c.getTargetId());
            if (cs != null) {
                vo.setTargetName(cs.getTitle());
                vo.setTargetCover(cs.getCover());
                vo.setTargetStatus(cs.getStatus());
            }
        }
        return vo;
    }
}
