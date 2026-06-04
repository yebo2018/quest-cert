package com.questcert.modules.payment.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.questcert.modules.payment.config.PaymentProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {

    private final PaymentProperties properties;
    private AlipayClient alipayClient;

    @PostConstruct
    public void init() {
        if (!properties.getAlipay().isEnabled()) {
            log.info("支付宝支付未启用");
            return;
        }
        try {
            AlipayConfig config = new AlipayConfig();
            config.setServerUrl(properties.getAlipay().getGateway());
            config.setAppId(properties.getAlipay().getAppId());
            config.setPrivateKey(properties.getAlipay().getPrivateKey());
            config.setAlipayPublicKey(properties.getAlipay().getAlipayPublicKey());
            config.setFormat("json");
            config.setCharset("UTF-8");
            config.setSignType("RSA2");
            alipayClient = new DefaultAlipayClient(config);
            log.info("支付宝支付初始化成功");
        } catch (Exception e) {
            log.warn("支付宝支付初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 创建支付宝电脑网站支付表单
     * @return HTML 表单（前端直接渲染跳转）
     */
    public String createPagePay(String orderNo, String subject, BigDecimal amount) throws AlipayApiException {
        if (alipayClient == null) {
            throw new RuntimeException("支付宝支付未配置");
        }

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(properties.getAlipay().getNotifyUrl());
        request.setReturnUrl(properties.getAlipay().getReturnUrl());

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(orderNo);
        model.setSubject(subject);
        model.setTotalAmount(amount.toPlainString());
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        request.setBizModel(model);

        AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
        return response.getBody(); // HTML 表单
    }

    /**
     * 验证支付宝异步通知签名
     */
    public boolean verifyNotification(Map<String, String> params) throws AlipayApiException {
        return AlipaySignature.rsaCheckV1(
                params,
                properties.getAlipay().getAlipayPublicKey(),
                "UTF-8",
                "RSA2");
    }

    public boolean isEnabled() {
        return properties.getAlipay().isEnabled() && alipayClient != null;
    }
}
