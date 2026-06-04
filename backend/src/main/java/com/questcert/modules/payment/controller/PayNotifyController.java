package com.questcert.modules.payment.controller;

import com.questcert.modules.payment.service.AlipayService;
import com.questcert.modules.payment.service.UnifiedPayService;
import com.questcert.modules.payment.service.WechatPayService;
import com.wechat.pay.java.service.payments.model.Transaction;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付异步回调接口（无需认证）
 */
@Slf4j
@RestController
@RequestMapping("/payment/notify")
@RequiredArgsConstructor
public class PayNotifyController {

    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;
    private final UnifiedPayService unifiedPayService;

    /**
     * 微信支付回调
     */
    @PostMapping("/wechat")
    public Map<String, String> wechatNotify(HttpServletRequest request) {
        Map<String, String> result = new HashMap<>();
        try {
            String serialNumber = request.getHeader("Wechatpay-Serial");
            String nonce = request.getHeader("Wechatpay-Nonce");
            String timestamp = request.getHeader("Wechatpay-Timestamp");
            String signature = request.getHeader("Wechatpay-Signature");

            StringBuilder body = new StringBuilder();
            try (BufferedReader reader = request.getReader()) {
                String line;
                while ((line = reader.readLine()) != null) body.append(line);
            }

            Transaction transaction = wechatPayService.parseNotification(
                    serialNumber, nonce, timestamp, signature, body.toString());

            if (Transaction.TradeStateEnum.SUCCESS.equals(transaction.getTradeState())) {
                unifiedPayService.confirmPayment(transaction.getOutTradeNo());
            }

            result.put("code", "SUCCESS");
            result.put("message", "OK");
        } catch (Exception e) {
            log.error("微信支付回调处理失败", e);
            result.put("code", "FAIL");
            result.put("message", e.getMessage());
        }
        return result;
    }

    /**
     * 支付宝回调
     */
    @PostMapping("/alipay")
    public String alipayNotify(HttpServletRequest request) {
        try {
            Map<String, String> params = new HashMap<>();
            request.getParameterMap().forEach((k, v) -> params.put(k, v[0]));

            boolean verified = alipayService.verifyNotification(params);
            if (!verified) {
                log.warn("支付宝回调签名验证失败");
                return "failure";
            }

            String tradeStatus = params.get("trade_status");
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                String orderNo = params.get("out_trade_no");
                unifiedPayService.confirmPayment(orderNo);
            }

            return "success";
        } catch (Exception e) {
            log.error("支付宝回调处理失败", e);
            return "failure";
        }
    }
}
