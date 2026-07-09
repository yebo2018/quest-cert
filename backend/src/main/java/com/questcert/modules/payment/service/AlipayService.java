package com.questcert.modules.payment.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.questcert.modules.payment.entity.PayConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 支付宝电脑网站支付 + 回调验签。
 * 配置来源为数据库(sys_pay_config)，由超管在后台维护，保存后调用 reload() 立即生效。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {

    private final PayConfigService payConfigService;

    private volatile AlipayClient alipayClient;
    private volatile PayConfig current;

    @PostConstruct
    public void init() {
        reload();
    }

    /** 从数据库重新加载配置并初始化 SDK（超管保存后调用） */
    public synchronized void reload() {
        PayConfig cfg = payConfigService.getRaw(PayConfigService.ALIPAY);
        this.current = cfg;
        this.alipayClient = null;

        if (cfg.getEnabled() == null || !cfg.getEnabled()) {
            log.info("支付宝支付未启用");
            return;
        }
        if (isBlank(cfg.getAliAppId()) || isBlank(cfg.getAliPrivateKey())
                || isBlank(cfg.getAliPublicKey()) || isBlank(cfg.getAliGateway())) {
            log.warn("支付宝支付已启用但配置不完整，跳过初始化（请在后台补全 AppID/应用私钥/支付宝公钥/网关）");
            return;
        }
        try {
            AlipayConfig config = new AlipayConfig();
            config.setServerUrl(cfg.getAliGateway());
            config.setAppId(cfg.getAliAppId());
            config.setPrivateKey(cfg.getAliPrivateKey());
            config.setAlipayPublicKey(cfg.getAliPublicKey());
            config.setFormat("json");
            config.setCharset("UTF-8");
            config.setSignType("RSA2");
            this.alipayClient = new DefaultAlipayClient(config);
            log.info("支付宝支付初始化成功 (appId={})", cfg.getAliAppId());
        } catch (Exception e) {
            this.alipayClient = null;
            log.warn("支付宝支付初始化失败: {}", e.getMessage());
        }
    }

    /**
     * 创建支付宝电脑网站支付表单
     * @return HTML 表单（前端直接渲染跳转）
     */
    public String createPagePay(String orderNo, String subject, BigDecimal amount) throws AlipayApiException {
        AlipayClient client = this.alipayClient;
        PayConfig cfg = this.current;
        if (client == null || cfg == null) {
            throw new RuntimeException("支付宝支付未配置");
        }

        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(cfg.getNotifyUrl());
        request.setReturnUrl(cfg.getReturnUrl());

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(orderNo);
        model.setSubject(subject);
        model.setTotalAmount(amount.toPlainString());
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        request.setBizModel(model);

        AlipayTradePagePayResponse response = client.pageExecute(request);
        return response.getBody(); // HTML 表单
    }

    /**
     * 验证支付宝异步通知签名
     */
    public boolean verifyNotification(Map<String, String> params) throws AlipayApiException {
        PayConfig cfg = this.current;
        if (cfg == null || isBlank(cfg.getAliPublicKey())) {
            throw new RuntimeException("支付宝支付未配置");
        }
        return AlipaySignature.rsaCheckV1(
                params,
                cfg.getAliPublicKey(),
                "UTF-8",
                "RSA2");
    }

    public boolean isEnabled() {
        return alipayClient != null;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
