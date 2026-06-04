package com.questcert.modules.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.PayTransaction;
import com.questcert.modules.payment.entity.UserWallet;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import com.questcert.modules.payment.mapper.PayTransactionMapper;
import com.questcert.modules.payment.mapper.UserWalletMapper;
import com.questcert.modules.exam.entity.ExamRecord;
import com.questcert.modules.exam.mapper.ExamRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final UserWalletMapper walletMapper;
    private final PayOrderMapper orderMapper;
    private final PayTransactionMapper transactionMapper;
    private final ExamRecordMapper examRecordMapper;

    public UserWallet getOrCreateWallet(Long userId) {
        UserWallet wallet = walletMapper.selectOne(
                new LambdaQueryWrapper<UserWallet>().eq(UserWallet::getUserId, userId));
        if (wallet == null) {
            wallet = new UserWallet();
            wallet.setUserId(userId);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setVersion(0);
            walletMapper.insert(wallet);
        }
        return wallet;
    }

    @Transactional
    public void recharge(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "充值金额必须大于0");
        }

        UserWallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        int updated = walletMapper.updateById(wallet);
        if (updated == 0) throw new BusinessException(ResultCode.BAD_REQUEST, "操作失败，请重试");

        String orderNo = "RC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);
        PayOrder order = new PayOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(1);
        order.setAmount(amount);
        order.setStatus(1);
        order.setRemark("余额充值");
        orderMapper.insert(order);

        PayTransaction tx = new PayTransaction();
        tx.setUserId(userId);
        tx.setType(1);
        tx.setAmount(amount);
        tx.setBalanceAfter(wallet.getBalance());
        tx.setDescription("充值 ¥" + amount);
        tx.setOrderNo(orderNo);
        transactionMapper.insert(tx);
    }

    @Transactional
    public String purchaseExam(Long userId, Long examId, BigDecimal price, String examTitle) {
        UserWallet wallet = getOrCreateWallet(userId);
        if (wallet.getBalance().compareTo(price) < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "余额不足，请先充值");
        }

        // 检查是否已购买
        Long existing = orderMapper.selectCount(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getUserId, userId).eq(PayOrder::getExamId, examId)
                .eq(PayOrder::getOrderType, 2).eq(PayOrder::getStatus, 1));
        if (existing > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "已购买该考试");
        }

        wallet.setBalance(wallet.getBalance().subtract(price));
        int updated = walletMapper.updateById(wallet);
        if (updated == 0) throw new BusinessException(ResultCode.BAD_REQUEST, "操作失败，请重试");

        String orderNo = "EX" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);
        PayOrder order = new PayOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(2);
        order.setAmount(price);
        order.setExamId(examId);
        order.setStatus(1);
        order.setRemark("购买考试: " + examTitle);
        orderMapper.insert(order);

        PayTransaction tx = new PayTransaction();
        tx.setUserId(userId);
        tx.setType(2);
        tx.setAmount(price);
        tx.setBalanceAfter(wallet.getBalance());
        tx.setDescription("购买考试: " + examTitle);
        tx.setOrderNo(orderNo);
        transactionMapper.insert(tx);

        return orderNo;
    }

    public boolean hasPurchased(Long userId, Long examId) {
        return orderMapper.selectCount(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getUserId, userId).eq(PayOrder::getExamId, examId)
                .eq(PayOrder::getOrderType, 2).eq(PayOrder::getStatus, 1)) > 0;
    }

    /**
     * 学生申请退款（改为申请制）
     */
    public void applyRefund(Long userId, Long orderId, String reason) {
        PayOrder order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) throw new BusinessException(ResultCode.NOT_FOUND);
        if (order.getStatus() != 1) throw new BusinessException(ResultCode.BAD_REQUEST, "订单状态不支持退款");
        if (order.getRefundStatus() != null && order.getRefundStatus() == 1) throw new BusinessException(ResultCode.BAD_REQUEST, "退款申请已提交，请等待审核");

        // 付费考试：已参加则不可退
        if (order.getOrderType() == 2 && order.getExamId() != null) {
            Long recordCount = examRecordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                    .eq(ExamRecord::getExamId, order.getExamId())
                    .eq(ExamRecord::getUserId, userId));
            if (recordCount > 0) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "已参加考试，无法退款");
            }
        }

        order.setRefundStatus(1); // 申请中
        order.setRefundReason(reason != null ? reason : "用户申请退款");
        orderMapper.updateById(order);
    }

    /**
     * 管理员审核退款
     */
    @Transactional
    public void approveRefund(Long orderId, boolean approved) {
        PayOrder order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException(ResultCode.NOT_FOUND);
        if (order.getRefundStatus() == null || order.getRefundStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "无待审核的退款申请");
        }

        if (!approved) {
            order.setRefundStatus(3); // 已拒绝
            orderMapper.updateById(order);
            return;
        }

        // 通过：执行退款
        Long userId = order.getUserId();
        UserWallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance().add(order.getAmount()));
        walletMapper.updateById(wallet);

        order.setStatus(2); // 已退款
        order.setRefundStatus(2); // 已通过
        orderMapper.updateById(order);

        PayTransaction tx = new PayTransaction();
        tx.setUserId(userId);
        tx.setType(1);
        tx.setAmount(order.getAmount());
        tx.setBalanceAfter(wallet.getBalance());
        tx.setDescription("退款: " + order.getRemark());
        tx.setOrderNo(order.getOrderNo());
        transactionMapper.insert(tx);
    }
}
