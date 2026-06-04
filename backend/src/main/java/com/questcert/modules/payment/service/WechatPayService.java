package com.questcert.modules.payment.service;

import com.questcert.modules.payment.config.PaymentProperties;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.model.Transaction;
import com.wechat.pay.java.service.payments.nativepay.NativePayService;
import com.wechat.pay.java.service.payments.nativepay.model.Amount;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayRequest;
import com.wechat.pay.java.service.payments.nativepay.model.PrepayResponse;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayService {

    private final PaymentProperties properties;
    private NativePayService nativePayService;
    private Config config;

    @PostConstruct
    public void init() {
        if (!properties.getWechat().isEnabled()) {
            log.info("微信支付未启用");
            return;
        }
        try {
            config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(properties.getWechat().getMchId())
                    .privateKeyFromPath(properties.getWechat().getPrivateKeyPath())
                    .merchantSerialNumber(properties.getWechat().getSerialNumber())
                    .apiV3Key(properties.getWechat().getApiV3Key())
                    .build();
            nativePayService = new NativePayService.Builder().config(config).build();
            log.info("微信支付初始化成功");
        } catch (Exception e) {
            log.warn("微信支付初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 创建微信支付 Native 二维码订单
     * @return 支付二维码 URL (code_url)
     */
    public String createNativeOrder(String orderNo, String description, BigDecimal amount) {
        if (nativePayService == null) {
            throw new RuntimeException("微信支付未配置");
        }

        PrepayRequest request = new PrepayRequest();
        request.setAppid(properties.getWechat().getAppId());
        request.setMchid(properties.getWechat().getMchId());
        request.setDescription(description);
        request.setOutTradeNo(orderNo);
        request.setNotifyUrl(properties.getWechat().getNotifyUrl());

        Amount amountObj = new Amount();
        amountObj.setTotal(amount.multiply(BigDecimal.valueOf(100)).intValue()); // 单位：分
        request.setAmount(amountObj);

        PrepayResponse response = nativePayService.prepay(request);
        return response.getCodeUrl();
    }

    /**
     * 验证微信支付回调并解析
     */
    public Transaction parseNotification(String serialNumber, String nonce, String timestamp, String signature, String body) {
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serialNumber)
                .nonce(nonce)
                .timestamp(timestamp)
                .signature(signature)
                .body(body)
                .build();

        NotificationParser parser = new NotificationParser((NotificationConfig) config);
        return parser.parse(requestParam, Transaction.class);
    }

    public boolean isEnabled() {
        return properties.getWechat().isEnabled() && nativePayService != null;
    }
}
