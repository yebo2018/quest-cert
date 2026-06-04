package com.questcert.modules.payment.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.questcert.common.result.Result;
import com.questcert.config.security.RequireRole;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.payment.config.PayChannel;
import com.questcert.modules.payment.entity.PayOrder;
import com.questcert.modules.payment.entity.UserWallet;
import com.questcert.modules.payment.mapper.PayOrderMapper;
import com.questcert.modules.payment.service.UnifiedPayService;
import com.questcert.modules.payment.service.WalletService;
import lombok.Data;
import com.questcert.config.security.OperationLog;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final WalletService walletService;
    private final UnifiedPayService unifiedPayService;
    private final PayOrderMapper orderMapper;

    /**
     * 获取可用支付渠道
     */
    @GetMapping("/channels")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<Map<String, Boolean>> getChannels() {
        return Result.success(unifiedPayService.getAvailableChannels());
    }

    /**
     * 查询钱包余额
     */
    @GetMapping("/wallet")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<WalletVO> getWallet() {
        UserWallet wallet = walletService.getOrCreateWallet(SecurityUtils.getCurrentUserId());
        WalletVO vo = new WalletVO();
        vo.setBalance(wallet.getBalance());
        return Result.success(vo);
    }

    /**
     * 充值（支持余额模拟/微信/支付宝）
     */
    @PostMapping("/wallet/recharge")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    @OperationLog("用户充值")
    public Result<UnifiedPayService.PayResultVO> recharge(@RequestBody RechargeRequest req) {
        PayChannel channel = PayChannel.valueOf(req.getChannel() != null ? req.getChannel() : "BALANCE");
        return Result.success(unifiedPayService.createRechargeOrder(channel, req.getAmount()));
    }

    /**
     * 购买考试（支持余额/微信/支付宝）
     */
    @PostMapping("/purchase")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    @OperationLog("购买考试")
    public Result<UnifiedPayService.PayResultVO> purchase(@RequestBody PurchaseRequest req) {
        PayChannel channel = PayChannel.valueOf(req.getChannel() != null ? req.getChannel() : "BALANCE");
        return Result.success(unifiedPayService.createPurchaseOrder(req.getExamId(), channel));
    }

    /**
     * 查询我的订单
     */
    @GetMapping("/orders")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<Page<PayOrder>> myOrders(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        Page<PayOrder> p = new Page<>(page, size);
        return Result.success(orderMapper.selectPage(p, new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getUserId, SecurityUtils.getCurrentUserId())
                .orderByDesc(PayOrder::getCreateTime)));
    }

    /**
     * 申请退款（学生提交）
     */
    @PostMapping("/orders/{orderId}/refund")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<Void> applyRefund(@PathVariable Long orderId, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        walletService.applyRefund(SecurityUtils.getCurrentUserId(), orderId, reason);
        return Result.success();
    }

    /**
     * 审核退款（管理员操作）
     */
    @PostMapping("/orders/{orderId}/refund-audit")
    @RequireRole({"SUPER_ADMIN"})
    @OperationLog("审核退款")
    public Result<Void> auditRefund(@PathVariable Long orderId, @RequestBody Map<String, Boolean> body) {
        walletService.approveRefund(orderId, body.getOrDefault("approved", false));
        return Result.success();
    }

    /**
     * 查询订单支付状态（前端轮询）
     */
    @GetMapping("/orders/status")
    @RequireRole({"SUPER_ADMIN", "TEACHER", "STUDENT"})
    public Result<OrderStatusVO> queryOrderStatus(@RequestParam String orderNo) {
        PayOrder order = orderMapper.selectOne(
                new LambdaQueryWrapper<PayOrder>().eq(PayOrder::getOrderNo, orderNo));
        OrderStatusVO vo = new OrderStatusVO();
        vo.setOrderNo(orderNo);
        vo.setStatus(order != null ? order.getStatus() : -1);
        vo.setPaid(order != null && order.getStatus() == 1);
        return Result.success(vo);
    }

    @Data
    public static class WalletVO {
        private BigDecimal balance;
    }

    @Data
    public static class RechargeRequest {
        private BigDecimal amount;
        private String channel; // BALANCE / WECHAT / ALIPAY
    }

    @Data
    public static class PurchaseRequest {
        private Long examId;
        private String channel; // BALANCE / WECHAT / ALIPAY
    }

    @Data
    public static class OrderStatusVO {
        private String orderNo;
        private Integer status;
        private Boolean paid;
    }
}
