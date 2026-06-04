package com.questcert.modules.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.PayTransaction;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import com.questcert.modules.payment.mapper.PayTransactionMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceService {

    private final PayOrderMapper orderMapper;
    private final PayTransactionMapper transactionMapper;

    public FinanceOverviewVO getOverview() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        List<PayOrder> allPaidOrders = orderMapper.selectList(
                new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getStatus, 1).eq(PayOrder::getOrderType, 2));

        BigDecimal totalIncome = allPaidOrders.stream().map(PayOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal todayIncome = allPaidOrders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().isAfter(todayStart))
                .map(PayOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal monthIncome = allPaidOrders.stream()
                .filter(o -> o.getCreateTime() != null && o.getCreateTime().isAfter(monthStart))
                .map(PayOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<PayOrder> refundOrders = orderMapper.selectList(
                new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getStatus, 2));
        BigDecimal totalRefund = refundOrders.stream().map(PayOrder::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Long totalOrders = orderMapper.selectCount(new LambdaQueryWrapper<>());

        FinanceOverviewVO vo = new FinanceOverviewVO();
        vo.setTodayIncome(todayIncome);
        vo.setMonthIncome(monthIncome);
        vo.setTotalIncome(totalIncome);
        vo.setTotalOrders(totalOrders);
        vo.setTotalRefund(totalRefund);
        return vo;
    }

    public Page<PayOrder> pageAllOrders(int page, int size, Integer orderType, Integer status) {
        Page<PayOrder> p = new Page<>(page, size);
        LambdaQueryWrapper<PayOrder> w = new LambdaQueryWrapper<>();
        if (orderType != null) w.eq(PayOrder::getOrderType, orderType);
        if (status != null) w.eq(PayOrder::getStatus, status);
        w.orderByDesc(PayOrder::getCreateTime);
        return orderMapper.selectPage(p, w);
    }

    public Page<PayTransaction> pageTransactions(int page, int size, Integer type) {
        Page<PayTransaction> p = new Page<>(page, size);
        LambdaQueryWrapper<PayTransaction> w = new LambdaQueryWrapper<>();
        if (type != null) w.eq(PayTransaction::getType, type);
        w.orderByDesc(PayTransaction::getCreateTime);
        return transactionMapper.selectPage(p, w);
    }

    @Data
    public static class FinanceOverviewVO {
        private BigDecimal todayIncome;
        private BigDecimal monthIncome;
        private BigDecimal totalIncome;
        private Long totalOrders;
        private BigDecimal totalRefund;
    }
}
