package com.questcert.modules.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 支付渠道配置（微信/支付宝），一行一个渠道。
 * 超管在后台维护，WechatPayService/AlipayService 运行时从这里读取并重载。
 */
@Data
@TableName("sys_pay_config")
public class PayConfig implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 渠道: WECHAT / ALIPAY */
    private String channel;

    /** 是否启用 */
    private Boolean enabled;

    // ===== 微信支付 =====
    private String wxAppId;
    private String wxMchId;
    private String wxApiV3Key;
    private String wxSerialNumber;
    private String wxPrivateKey;

    // ===== 支付宝 =====
    private String aliAppId;
    private String aliPrivateKey;
    private String aliPublicKey;
    private String aliGateway;

    // ===== 通用回调 =====
    private String notifyUrl;
    private String returnUrl;

    private String updateBy;
    private LocalDateTime updateTime;
    private LocalDateTime createTime;

    /**
     * 返回一个仅用于「操作日志/审计」序列化的副本：所有密钥类字段替换为占位符，
     * 避免明文私钥/APIv3Key 落入 sys_operation_log。展示字段（AppId/商户号等）保留。
     */
    public PayConfig maskedForLog() {
        PayConfig c = new PayConfig();
        c.id = this.id;
        c.channel = this.channel;
        c.enabled = this.enabled;
        c.wxAppId = this.wxAppId;
        c.wxMchId = this.wxMchId;
        c.wxSerialNumber = this.wxSerialNumber;
        c.wxApiV3Key = mask(this.wxApiV3Key);
        c.wxPrivateKey = mask(this.wxPrivateKey);
        c.aliAppId = this.aliAppId;
        c.aliGateway = this.aliGateway;
        c.aliPrivateKey = mask(this.aliPrivateKey);
        c.aliPublicKey = mask(this.aliPublicKey);
        c.notifyUrl = this.notifyUrl;
        c.returnUrl = this.returnUrl;
        c.updateBy = this.updateBy;
        return c;
    }

    private static String mask(String s) {
        return (s == null || s.isBlank()) ? s : "********";
    }
}
