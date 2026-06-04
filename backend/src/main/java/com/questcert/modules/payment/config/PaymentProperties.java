package com.questcert.modules.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "payment")
public class PaymentProperties {

    private WechatConfig wechat = new WechatConfig();
    private AlipayConfig alipay = new AlipayConfig();

    @Data
    public static class WechatConfig {
        private boolean enabled = false;
        private String appId;
        private String mchId;
        private String apiV3Key;
        private String privateKeyPath;
        private String serialNumber;
        private String notifyUrl;
    }

    @Data
    public static class AlipayConfig {
        private boolean enabled = false;
        private String appId;
        private String privateKey;
        private String alipayPublicKey;
        private String notifyUrl;
        private String returnUrl;
        private String gateway;
    }
}
