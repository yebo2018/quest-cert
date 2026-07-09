package com.questcert.modules.payment.service;

import com.questcert.common.exception.BusinessException;
import com.questcert.modules.payment.entity.PayConfig;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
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
import java.math.RoundingMode;

/**
 * 微信支付 Native 下单 + 回调验签。
 * 配置来源为数据库(sys_pay_config)，由超管在后台维护，保存后调用 reload() 立即生效。
 *
 * 线程安全：config + service + 业务配置封装为不可变快照 {@link WxRuntime}，
 * 用单个 volatile 引用整体替换；读路径取一次引用后全程使用同一快照，杜绝跨字段撕裂。
 * reload 失败时保留旧快照，不中断已生效的收款通道。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WechatPayService {

    private final PayConfigService payConfigService;

    /** 不可变运行时快照：三者要么同时存在（已生效），要么整体为 null（未生效） */
    private record WxRuntime(RSAAutoCertificateConfig config, NativePayService service, PayConfig cfg) {}

    private volatile WxRuntime runtime;

    @PostConstruct
    public void init() {
        reload();
    }

    /**
     * 从数据库重新加载配置并初始化 SDK（超管保存后调用）。
     * 先用局部变量构建新快照，全部成功后再原子替换；
     * 未启用/配置不完整 → 置空快照（明确未生效）；
     * 构建异常 → 保留旧快照并抛出，让调用方知道保存未生效。
     */
    public synchronized void reload() {
        PayConfig cfg = payConfigService.getRaw(PayConfigService.WECHAT);

        if (cfg.getEnabled() == null || !cfg.getEnabled()) {
            this.runtime = null;
            log.info("微信支付未启用");
            return;
        }
        if (isBlank(cfg.getWxMchId()) || isBlank(cfg.getWxPrivateKey())
                || isBlank(cfg.getWxSerialNumber()) || isBlank(cfg.getWxApiV3Key())
                || isBlank(cfg.getWxAppId())) {
            this.runtime = null;
            log.warn("微信支付已启用但配置不完整，跳过初始化（请在后台补全 AppID/商户号/序列号/APIv3密钥/私钥）");
            return;
        }
        try {
            RSAAutoCertificateConfig newConfig = new RSAAutoCertificateConfig.Builder()
                    .merchantId(cfg.getWxMchId())
                    .privateKey(cfg.getWxPrivateKey())          // 直接使用 PEM 字符串
                    .merchantSerialNumber(cfg.getWxSerialNumber())
                    .apiV3Key(cfg.getWxApiV3Key())
                    .build();
            NativePayService newSvc = new NativePayService.Builder().config(newConfig).build();
            // 全部构建成功后原子替换
            this.runtime = new WxRuntime(newConfig, newSvc, cfg);
            log.info("微信支付初始化成功 (mchId={})", cfg.getWxMchId());
        } catch (Exception e) {
            // 保留旧快照，不清空已生效配置；抛出让超管知道本次保存未生效
            log.warn("微信支付初始化失败，保留上一次生效配置", e);
            throw new BusinessException("微信支付配置初始化失败（请检查商户私钥/序列号/APIv3密钥格式）：" + e.getMessage());
        }
    }

    /**
     * 创建微信支付 Native 二维码订单
     * @return 支付二维码 URL (code_url)
     */
    public String createNativeOrder(String orderNo, String description, BigDecimal amount) {
        WxRuntime rt = this.runtime;
        if (rt == null) {
            throw new BusinessException("微信支付未配置或未生效");
        }
        PrepayRequest request = new PrepayRequest();
        request.setAppid(rt.cfg().getWxAppId());
        request.setMchid(rt.cfg().getWxMchId());
        request.setDescription(description);
        request.setOutTradeNo(orderNo);
        request.setNotifyUrl(rt.cfg().getNotifyUrl());

        Amount amountObj = new Amount();
        amountObj.setTotal(toCents(amount)); // 单位：分
        request.setAmount(amountObj);

        PrepayResponse response = rt.service().prepay(request);
        return response.getCodeUrl();
    }

    /**
     * 验证微信支付回调并解析。用同一快照的 config，避免与下单读取到不同代次配置。
     */
    public Transaction parseNotification(String serialNumber, String nonce, String timestamp, String signature, String body) {
        WxRuntime rt = this.runtime;
        if (rt == null) {
            throw new BusinessException("微信支付未配置或未生效");
        }
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(serialNumber)
                .nonce(nonce)
                .timestamp(timestamp)
                .signature(signature)
                .body(body)
                .build();
        // RSAAutoCertificateConfig 实现了 NotificationConfig，直接传入无需强转
        NotificationParser parser = new NotificationParser(rt.config());
        return parser.parse(requestParam, Transaction.class);
    }

    public boolean isEnabled() {
        return runtime != null;
    }

    /** 元 → 分，四舍五入到分后放大 100，避免 intValue() 截断与浮点误差 */
    private int toCents(BigDecimal yuan) {
        if (yuan == null || yuan.signum() <= 0) {
            throw new BusinessException("支付金额非法");
        }
        return yuan.setScale(2, RoundingMode.HALF_UP).movePointRight(2).intValueExact();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
