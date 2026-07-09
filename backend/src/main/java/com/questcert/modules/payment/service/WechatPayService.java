package com.questcert.modules.payment.service;

import com.questcert.modules.payment.entity.PayConfig;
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

/**
 * 微信支付 Native 下单 + 回调验签。
 * 配置来源为数据库(sys_pay_config)，由超管在后台维护，保存后调用 reload() 立即生效。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayService {

    private final PayConfigService payConfigService;

    private volatile NativePayService nativePayService;
    private volatile Config config;
    private volatile PayConfig current;

    @PostConstruct
    public void init() {
        reload();
    }

    /** 从数据库重新加载配置并初始化 SDK（超管保存后调用） */
    public synchronized void reload() {
        PayConfig cfg = payConfigService.getRaw(PayConfigService.WECHAT);
        this.current = cfg;
        this.nativePayService = null;
        this.config = null;

        if (cfg.getEnabled() == null || !cfg.getEnabled()) {
            log.info("微信支付未启用");
            return;
        }
        if (isBlank(cfg.getWxMchId()) || isBlank(cfg.getWxPrivateKey())
                || isBlank(cfg.getWxSerialNumber()) || isBlank(cfg.getWxApiV3Key())
                || isBlank(cfg.getWxAppId())) {
            log.warn("微信支付已启用但配置不完整，跳过初始化（请在后台补全 AppID/商户号/序列号/APIv3密钥/私钥）");
            return;
        }
        try {
            this.config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(cfg.getWxMchId())
                    .privateKey(cfg.getWxPrivateKey())          // 直接使用 PEM 字符串
                    .merchantSerialNumber(cfg.getWxSerialNumber())
                    .apiV3Key(cfg.getWxApiV3Key())
                    .build();
            this.nativePayService = new NativePayService.Builder().config(config).build();
            log.info("微信支付初始化成功 (mchId={})", cfg.getWxMchId());
        } catch (Exception e) {
            this.config = null;
            this.nativePayService = null;
            log.warn("微信支付初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 创建微信支付 Native 二维码订单
     * @return 支付二维码 URL (code_url)
     */
    public String createNativeOrder(String orderNo, String description, BigDecimal amount) {
        NativePayService svc = this.nativePayService;
        PayConfig cfg = this.current;
        if (svc == null || cfg == null) {
            throw new RuntimeException("微信支付未配置");
        }

        PrepayRequest request = new PrepayRequest();
        request.setAppid(cfg.getWxAppId());
        request.setMchid(cfg.getWxMchId());
        request.setDescription(description);
        request.setOutTradeNo(orderNo);
        request.setNotifyUrl(cfg.getNotifyUrl());

        Amount amountObj = new Amount();
        amountObj.setTotal(amount.multiply(BigDecimal.valueOf(100)).intValue()); // 单位：分
        request.setAmount(amountObj);

        PrepayResponse response = svc.prepay(request);
        return response.getCodeUrl();
    }

    /**
     * 验证微信支付回调并解析
     */
    public Transaction parseNotification(String serialNumber, String nonce, String timestamp, String signature, String body) {
        Config cfg = this.config;
        if (cfg == null) {
            throw new RuntimeException("微信支付未配置");
        }
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serialNumber)
                .nonce(nonce)
                .timestamp(timestamp)
                .signature(signature)
                .body(body)
                .build();

        NotificationParser parser = new NotificationParser((NotificationConfig) cfg);
        return parser.parse(requestParam, Transaction.class);
    }

    public boolean isEnabled() {
        return nativePayService != null;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
