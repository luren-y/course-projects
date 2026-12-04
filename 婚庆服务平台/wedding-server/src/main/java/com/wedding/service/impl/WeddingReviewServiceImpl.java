package com.wedding.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.entity.SysUser;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingPackage;
import com.wedding.entity.WeddingReview;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.mapper.WeddingReviewMapper;
import com.wedding.service.SysUserService;
import com.wedding.service.WeddingPackageService;
import com.wedding.service.WeddingReviewService;
import com.wedding.vo.ReviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 套餐评价服务实现
 */
@Slf4j
@Service
public class WeddingReviewServiceImpl extends ServiceImpl<WeddingReviewMapper, WeddingReview>
        implements WeddingReviewService {

    private static final int MAX_CONTENT = 500;

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private SysUserService userService;

    @Autowired
    private WeddingBookMapper bookMapper;

    @Override
    public void submit(Long userId, Long packageId, Integer rating, String content) {
        if (packageId == null) {
            throw new BusinessException("套餐不存在");
        }
        WeddingPackage pkg = packageService.getById(packageId);
        if (pkg == null) {
            throw new BusinessException("套餐不存在");
        }
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException("评分须为1-5星");
        }
        if (StrUtil.isBlank(content)) {
            throw new BusinessException("请填写评价内容");
        }
        if (content.length() > MAX_CONTENT) {
            throw new BusinessException("评价内容最长" + MAX_CONTENT + "字");
        }
        // 1) 必须有「已完成」订单
        boolean finished = bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                .eq(WeddingBook::getUserId, userId)
                .eq(WeddingBook::getPackageId, packageId)
                .eq(WeddingBook::getStatus, Constants.BOOK_STATUS_FINISHED)) > 0;
        if (!finished) {
            throw new BusinessException("完成该套餐的订单后才可发表评价");
        }
        // 2) 同套餐仅可评价一次
        boolean reviewed = count(new LambdaQueryWrapper<WeddingReview>()
                .eq(WeddingReview::getUserId, userId)
                .eq(WeddingReview::getPackageId, packageId)) > 0;
        if (reviewed) {
            throw new BusinessException("您已评价过该套餐,感谢支持~");
        }
        WeddingReview review = new WeddingReview();
        review.setPackageId(packageId);
        review.setUserId(userId);
        review.setRating(rating);
        review.setContent(content.trim());
        save(review);
        log.info("套餐评价成功: userId={} packageId={} rating={}", userId, packageId, rating);
    }

    @Override
    public PageResult<ReviewVO> pageByPackage(Long packageId, long page, long size) {
        Page<WeddingReview> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<WeddingReview>()
                        .eq(WeddingReview::getPackageId, packageId)
                        .orderByDesc(WeddingReview::getCreateTime));
        List<ReviewVO> vos = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos, p.getCurrent(), p.getSize());
    }

    @Override
    public Map<String, Object> stats(Long packageId) {
        Map<String, Object> m = new HashMap<>();
        List<WeddingReview> list = list(new LambdaQueryWrapper<WeddingReview>()
                .eq(WeddingReview::getPackageId, packageId));
        if (list.isEmpty()) {
            m.put("avg", 0);
            m.put("total", 0);
            return m;
        }
        double avg = list.stream().mapToInt(WeddingReview::getRating).average().orElse(0);
        m.put("avg", Math.round(avg * 10) / 10.0);
        m.put("total", list.size());
        return m;
    }

    @Override
    public Map<String, Object> check(Long userId, Long packageId) {
        Map<String, Object> m = new HashMap<>();
        boolean reviewed = count(new LambdaQueryWrapper<WeddingReview>()
                .eq(WeddingReview::getUserId, userId)
                .eq(WeddingReview::getPackageId, packageId)) > 0;
        boolean finished = bookMapper.selectCount(new LambdaQueryWrapper<WeddingBook>()
                .eq(WeddingBook::getUserId, userId)
                .eq(WeddingBook::getPackageId, packageId)
                .eq(WeddingBook::getStatus, Constants.BOOK_STATUS_FINISHED)) > 0;
        m.put("reviewed", reviewed);
        m.put("hasFinishedOrder", finished);
        m.put("canReview", finished && !reviewed);
        return m;
    }

    private ReviewVO toVO(WeddingReview r) {
        ReviewVO vo = new ReviewVO();
        vo.setId(r.getId());
        vo.setRating(r.getRating());
        vo.setContent(r.getContent());
        vo.setCreateTime(r.getCreateTime());
        SysUser user = userService.getById(r.getUserId());
        vo.setNickname(user != null && StrUtil.isNotBlank(user.getNickname())
                ? user.getNickname() : (user != null ? user.getUsername() : "匿名用户"));
        return vo;
    }
}
