package com.questcert.modules.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.exam.entity.ExamExam;
import com.questcert.modules.exam.mapper.ExamExamMapper;
import com.questcert.modules.payment.config.PayChannel;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.PayTransaction;
import com.questcert.modules.payment.entity.UserWallet;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import com.questcert.modules.payment.mapper.PayTransactionMapper;
import com.questcert.modules.payment.mapper.UserWalletMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnifiedPayService {

    private final WalletService walletService;
    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;
    private final PayOrderMapper orderMapper;
    private final PayTransactionMapper transactionMapper;
    private final UserWalletMapper walletMapper;
    private final ExamExamMapper examMapper;

    /**
     * 创建充值订单
     * @param channel 支付渠道: BALANCE(模拟)/WECHAT/ALIPAY
     * @param amount 充值金额
     * @return 支付信息（二维码URL / HTML表单 / 直接成功）
     */
    public PayResultVO createRechargeOrder(PayChannel channel, BigDecimal amount) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "金额必须大于0");
        }

        String orderNo = "RC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);

        if (channel == PayChannel.BALANCE) {
            // 模拟充值（直接到账）
            walletService.recharge(userId, amount);
            PayResultVO vo = new PayResultVO();
            vo.setOrderNo(orderNo);
            vo.setPayChannel(channel.name());
            vo.setStatus("SUCCESS");
            return vo;
        }

        // 创建待支付订单
        PayOrder order = new PayOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(1); // 充值
        order.setAmount(amount);
        order.setStatus(0); // 待支付
        order.setRemark("在线充值 ¥" + amount);
        orderMapper.insert(order);

        PayResultVO vo = new PayResultVO();
        vo.setOrderNo(orderNo);
        vo.setPayChannel(channel.name());

        try {
            if (channel == PayChannel.WECHAT) {
                if (!wechatPayService.isEnabled()) throw new BusinessException(ResultCode.BAD_REQUEST, "微信支付未开通");
                String codeUrl = wechatPayService.createNativeOrder(orderNo, "Quest-Cert充值", amount);
                vo.setPayUrl(codeUrl);
                vo.setStatus("PENDING");
            } else if (channel == PayChannel.ALIPAY) {
                if (!alipayService.isEnabled()) throw new BusinessException(ResultCode.BAD_REQUEST, "支付宝支付未开通");
                String form = alipayService.createPagePay(orderNo, "Quest-Cert充值", amount);
                vo.setPayForm(form);
                vo.setStatus("PENDING");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("创建支付订单失败", e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "创建支付订单失败: " + e.getMessage());
        }

        return vo;
    }

    /**
     * 创建购买考试订单
     */
    public PayResultVO createPurchaseOrder(Long examId, PayChannel channel) {
        Long userId = SecurityUtils.getCurrentUserId();

        ExamExam exam = examMapper.selectById(examId);
        if (exam == null) throw new BusinessException(ResultCode.NOT_FOUND, "考试不存在");
        if (exam.getPrice() == null || exam.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该考试为免费考试");
        }

        // 检查是否已购买
        Long existing = orderMapper.selectCount(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getUserId, userId).eq(PayOrder::getExamId, examId)
                .eq(PayOrder::getOrderType, 2).eq(PayOrder::getStatus, 1));
        if (existing > 0) throw new BusinessException(ResultCode.BAD_REQUEST, "已购买该考试");

        BigDecimal price = exam.getPrice();
        String orderNo = "EX" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 6);

        if (channel == PayChannel.BALANCE) {
            // 余额支付
            String resultOrderNo = walletService.purchaseExam(userId, examId, price, exam.getTitle());
            PayResultVO vo = new PayResultVO();
            vo.setOrderNo(resultOrderNo);
            vo.setPayChannel(channel.name());
            vo.setStatus("SUCCESS");
            return vo;
        }

        // 第三方支付 - 创建待支付订单
        PayOrder order = new PayOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setOrderType(2); // 购买考试
        order.setAmount(price);
        order.setExamId(examId);
        order.setStatus(0); // 待支付
        order.setRemark("购买考试: " + exam.getTitle());
        orderMapper.insert(order);

        PayResultVO vo = new PayResultVO();
        vo.setOrderNo(orderNo);
        vo.setPayChannel(channel.name());

        try {
            if (channel == PayChannel.WECHAT) {
                if (!wechatPayService.isEnabled()) throw new BusinessException(ResultCode.BAD_REQUEST, "微信支付未开通");
                String codeUrl = wechatPayService.createNativeOrder(orderNo, "购买考试: " + exam.getTitle(), price);
                vo.setPayUrl(codeUrl);
                vo.setStatus("PENDING");
            } else if (channel == PayChannel.ALIPAY) {
                if (!alipayService.isEnabled()) throw new BusinessException(ResultCode.BAD_REQUEST, "支付宝支付未开通");
                String form = alipayService.createPagePay(orderNo, "购买考试: " + exam.getTitle(), price);
                vo.setPayForm(form);
                vo.setStatus("PENDING");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("创建支付订单失败", e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "创建支付订单失败: " + e.getMessage());
        }

        return vo;
    }

    /**
     * 支付回调确认（微信/支付宝通知后调用）
     */
    @Transactional
    public void confirmPayment(String orderNo) {
        PayOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOrderNo, orderNo));
        if (order == null || order.getStatus() != 0) return;

        Long userId = order.getUserId();
        order.setStatus(1); // 已支付
        orderMapper.updateById(order);

        if (order.getOrderType() == 1) {
            // 充值 - 增加余额
            UserWallet wallet = walletService.getOrCreateWallet(userId);
            wallet.setBalance(wallet.getBalance().add(order.getAmount()));
            walletMapper.updateById(wallet);

            PayTransaction tx = new PayTransaction();
            tx.setUserId(userId);
            tx.setType(1);
            tx.setAmount(order.getAmount());
            tx.setBalanceAfter(wallet.getBalance());
            tx.setDescription("在线充值 ¥" + order.getAmount());
            tx.setOrderNo(orderNo);
            transactionMapper.insert(tx);
        }
        // 购考类型的订单支付成功后，学生即获得考试权限（通过 hasPurchased 查询 status=1 的订单）

        log.info("支付确认成功: orderNo={}, type={}, amount={}", orderNo, order.getOrderType(), order.getAmount());
    }

    /**
     * 获取支付渠道可用状态
     */
    public Map<String, Boolean> getAvailableChannels() {
        Map<String, Boolean> channels = new HashMap<>();
        channels.put("BALANCE", true);
        channels.put("WECHAT", wechatPayService.isEnabled());
        channels.put("ALIPAY", alipayService.isEnabled());
        return channels;
    }

    @Data
    public static class PayResultVO {
        private String orderNo;
        private String payChannel;
        private String status;      // SUCCESS / PENDING
        private String payUrl;      // 微信支付二维码 URL
        private String payForm;     // 支付宝 HTML 表单
    }
}
