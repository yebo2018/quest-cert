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
}
