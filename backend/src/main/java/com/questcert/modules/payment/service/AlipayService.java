package com.questcert.modules.payment.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.questcert.common.exception.BusinessException;
import com.questcert.modules.payment.entity.PayConfig;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * 支付宝电脑网站支付 + 回调验签。
 * 配置来源为数据库(sys_pay_config)，由超管在后台维护，保存后调用 reload() 立即生效。
 *
 * 线程安全：client + 业务配置封装为不可变快照 {@link AliRuntime}，单个 volatile 引用整体替换；
 * reload 失败保留旧快照，不中断已生效通道。回调验签使用 rsaCheckV2（校验全部参数，比 V1 更严格）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {

    private final PayConfigService payConfigService;

    private record AliRuntime(AlipayClient client, PayConfig cfg) {}

    private volatile AliRuntime runtime;

    @PostConstruct
    public void init() {
        reload();
    }

    /**
     * 从数据库重新加载配置并初始化 SDK（超管保存后调用）。
     * 局部变量构建成功后再原子替换；未启用/不完整置空快照；异常保留旧快照并抛出。
     */
    public synchronized void reload() {
        PayConfig cfg = payConfigService.getRaw(PayConfigService.ALIPAY);

        if (cfg.getEnabled() == null || !cfg.getEnabled()) {
            this.runtime = null;
            log.info("支付宝支付未启用");
            return;
        }
        if (isBlank(cfg.getAliAppId()) || isBlank(cfg.getAliPrivateKey())
                || isBlank(cfg.getAliPublicKey()) || isBlank(cfg.getAliGateway())) {
            this.runtime = null;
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
            AlipayClient newClient = new DefaultAlipayClient(config);
            this.runtime = new AliRuntime(newClient, cfg);
            log.info("支付宝支付初始化成功 (appId={})", cfg.getAliAppId());
        } catch (Exception e) {
            log.warn("支付宝支付初始化失败，保留上一次生效配置", e);
            throw new BusinessException("支付宝配置初始化失败（请检查应用私钥/支付宝公钥/网关格式）：" + e.getMessage());
        }
    }

    /**
     * 创建支付宝电脑网站支付表单
     * @return HTML 表单（前端直接渲染跳转）
     */
    public String createPagePay(String orderNo, String subject, BigDecimal amount) throws AlipayApiException {
        AliRuntime rt = this.runtime;
        if (rt == null) {
            throw new BusinessException("支付宝支付未配置或未生效");
        }
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(rt.cfg().getNotifyUrl());
        request.setReturnUrl(rt.cfg().getReturnUrl());

        AlipayTradePagePayModel model = new AlipayTradePagePayModel();
        model.setOutTradeNo(orderNo);
        model.setSubject(subject);
        model.setTotalAmount(normalizeAmount(amount));
        model.setProductCode("FAST_INSTANT_TRADE_PAY");
        request.setBizModel(model);

        AlipayTradePagePayResponse response = rt.client().pageExecute(request);
        return response.getBody(); // HTML 表单
    }

    /**
     * 验证支付宝异步通知签名。使用 rsaCheckV2 校验全部回调参数（V1 仅校验部分参数，存在被绕过风险）。
     */
    public boolean verifyNotification(Map<String, String> params) throws AlipayApiException {
        AliRuntime rt = this.runtime;
        if (rt == null || isBlank(rt.cfg().getAliPublicKey())) {
            throw new BusinessException("支付宝支付未配置或未生效");
        }
        return AlipaySignature.rsaCheckV2(
                params,
                rt.cfg().getAliPublicKey(),
                "UTF-8",
                "RSA2");
    }

    public boolean isEnabled() {
        return runtime != null;
    }

    /** 金额规范化：四舍五入到分，输出两位小数字符串，防止精度/格式问题 */
    private String normalizeAmount(BigDecimal yuan) {
        if (yuan == null || yuan.signum() <= 0) {
            throw new BusinessException("支付金额非法");
        }
        return yuan.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
