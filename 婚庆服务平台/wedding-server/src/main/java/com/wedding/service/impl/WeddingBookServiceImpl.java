package com.wedding.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wedding.common.BusinessException;
import com.wedding.common.Constants;
import com.wedding.common.PageResult;
import com.wedding.dto.BookDTO;
import com.wedding.entity.SysUser;
import com.wedding.entity.WeddingBook;
import com.wedding.entity.WeddingPackage;
import com.wedding.mapper.SysUserMapper;
import com.wedding.mapper.WeddingBookMapper;
import com.wedding.service.WeddingBookService;
import com.wedding.service.WeddingPackageService;
import com.wedding.vo.BookVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 预约订单服务实现
 */
@Service
public class WeddingBookServiceImpl extends ServiceImpl<WeddingBookMapper, WeddingBook>
        implements WeddingBookService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Autowired
    private WeddingPackageService packageService;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public void submit(Long userId, BookDTO dto) {
        // 套餐必须存在且上架
        WeddingPackage pkg = packageService.getById(dto.getPackageId());
        if (pkg == null || pkg.getStatus() == Constants.STATUS_DISABLED) {
            throw new BusinessException("套餐不存在或已下架");
        }
        // 日期校验:未来且最远2年
        LocalDate today = LocalDate.now();
        if (!dto.getWeddingDate().isAfter(today)) {
            throw new BusinessException("婚礼日期必须为未来日期");
        }
        if (dto.getWeddingDate().isAfter(today.plusYears(2))) {
            throw new BusinessException("婚礼日期最远不超过2年");
        }
        // 禁止重复预约:同用户+同套餐+同日期,存在待处理/已联系订单
        Long dup = count(new LambdaQueryWrapper<WeddingBook>()
                .eq(WeddingBook::getUserId, userId)
                .eq(WeddingBook::getPackageId, dto.getPackageId())
                .eq(WeddingBook::getWeddingDate, dto.getWeddingDate())
                .in(WeddingBook::getStatus,
                        Constants.BOOK_STATUS_PENDING, Constants.BOOK_STATUS_CONTACTED));
        if (dup > 0) {
            throw new BusinessException("您已预约过该套餐的同一日期,请勿重复提交");
        }

        WeddingBook book = new WeddingBook();
        book.setBookNo(generateBookNo());
        book.setUserId(userId);
        book.setPackageId(dto.getPackageId());
        book.setWeddingDate(dto.getWeddingDate());
        book.setGuestCount(dto.getGuestCount());
        book.setRemark(dto.getRemark());
        book.setStatus(Constants.BOOK_STATUS_PENDING);
        save(book);
    }

    @Override
    public PageResult<BookVO> myBooks(Long userId, long page, long size) {
        LambdaQueryWrapper<WeddingBook> qw = new LambdaQueryWrapper<>();
        qw.eq(WeddingBook::getUserId, userId)
                .orderByDesc(WeddingBook::getCreateTime);
        Page<WeddingBook> p = page(new Page<>(page, size), qw);
        List<BookVO> vos = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos, p.getCurrent(), p.getSize());
    }

    @Override
    public void cancel(Long userId, Long id) {
        WeddingBook book = getById(id);
        if (book == null || !book.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (book.getStatus() != Constants.BOOK_STATUS_PENDING) {
            throw new BusinessException("仅待处理订单可取消");
        }
        book.setStatus(Constants.BOOK_STATUS_CANCELED);
        updateById(book);
    }

    @Override
    public PageResult<BookVO> adminPage(long page, long size, Integer status, String keyword) {
        LambdaQueryWrapper<WeddingBook> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(WeddingBook::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(WeddingBook::getBookNo, keyword);
        }
        qw.orderByDesc(WeddingBook::getCreateTime);
        Page<WeddingBook> p = page(new Page<>(page, size), qw);
        List<BookVO> vos = p.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(p.getTotal(), vos, p.getCurrent(), p.getSize());
    }

    @Override
    public BookVO detail(Long id) {
        WeddingBook book = getById(id);
        if (book == null) {
            throw new BusinessException("订单不存在");
        }
        return toVO(book);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        WeddingBook book = getById(id);
        if (book == null) {
            throw new BusinessException("订单不存在");
        }
        if (status == null || (status != Constants.BOOK_STATUS_CONTACTED && status != Constants.BOOK_STATUS_FINISHED)) {
            throw new BusinessException("非法的状态变更");
        }
        if (book.getStatus() == Constants.BOOK_STATUS_FINISHED
                || book.getStatus() == Constants.BOOK_STATUS_CANCELED) {
            throw new BusinessException("已完成或已取消的订单不能再修改状态");
        }
        if (book.getStatus() == Constants.BOOK_STATUS_CONTACTED && status != Constants.BOOK_STATUS_FINISHED) {
            throw new BusinessException("已联系订单只能变更为已完成");
        }
        book.setStatus(status);
        updateById(book);
    }

    @Override
    public long countToday() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().plusDays(1).atStartOfDay();
        return count(new LambdaQueryWrapper<WeddingBook>()
                .ge(WeddingBook::getCreateTime, start)
                .lt(WeddingBook::getCreateTime, end));
    }

    @Override
    public List<Map<String, Object>> trend7() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.plusDays(1).atStartOfDay();
            Long cnt = count(new LambdaQueryWrapper<WeddingBook>()
                    .ge(WeddingBook::getCreateTime, start)
                    .lt(WeddingBook::getCreateTime, end));
            Map<String, Object> m = new HashMap<>();
            m.put("date", day.toString());
            m.put("count", cnt);
            result.add(m);
        }
        return result;
    }

    /** 生成订单号:BK+时间戳+4位随机 */
    private String generateBookNo() {
        return "BK" + LocalDateTime.now().format(NO_FORMATTER) + RandomUtil.randomNumbers(4);
    }

    /** 组装VO:订单+用户名+套餐信息 */
    private BookVO toVO(WeddingBook book) {
        BookVO vo = new BookVO();
        vo.setId(book.getId());
        vo.setBookNo(book.getBookNo());
        vo.setUserId(book.getUserId());
        vo.setPackageId(book.getPackageId());
        vo.setWeddingDate(book.getWeddingDate());
        vo.setGuestCount(book.getGuestCount());
        vo.setRemark(book.getRemark());
        vo.setStatus(book.getStatus());
        vo.setCreateTime(book.getCreateTime());

        SysUser user = userMapper.selectById(book.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
        }
        WeddingPackage pkg = packageService.getById(book.getPackageId());
        if (pkg != null) {
            vo.setPackageName(pkg.getName());
            vo.setPackageCover(pkg.getCover());
            vo.setPackageOffShelf(pkg.getStatus() == Constants.STATUS_DISABLED ? 1 : 0);
        }
        return vo;
    }
}
