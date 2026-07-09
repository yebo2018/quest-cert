package com.questcert.modules.payment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.questcert.modules.payment.entity.PayConfig;
import com.questcert.modules.payment.mapper.PayConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 支付渠道配置的读写中心。
 * - 配置存 DB（sys_pay_config），超管在后台维护。
 * - WechatPayService / AlipayService 通过本服务读取配置，并在超管保存后触发重载。
 * - 对外读取时敏感字段脱敏（密钥/私钥只返回是否已配置的掩码）。
 *
 * TODO(安全增强): 当前密钥/私钥在 sys_pay_config 中明文存储（与原 application.yml 明文一致，
 *   风险边界：内网部署 + 仅超管可读接口 + 操作日志已脱敏）。后续可引入列级 AES 加密
 *   （加密密钥来源建议走环境变量/KMS，避免与密文同库），读时解密、写时加密，接口层不受影响。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayConfigService {

    public static final String WECHAT = "WECHAT";
    public static final String ALIPAY = "ALIPAY";
    /** 脱敏占位：前端看到这个值表示"已配置、未改动"，保存时原样传回则保留原值 */
    public static final String MASK = "********";

    private final PayConfigMapper mapper;

    /** 读取某渠道的原始配置（含明文密钥），仅供支付服务内部初始化使用 */
    public PayConfig getRaw(String channel) {
        PayConfig cfg = mapper.selectOne(new LambdaQueryWrapper<PayConfig>()
                .eq(PayConfig::getChannel, channel));
        if (cfg == null) {
            cfg = new PayConfig();
            cfg.setChannel(channel);
            cfg.setEnabled(false);
        }
        return cfg;
    }

    /** 读取脱敏后的配置（供后台展示） */
    public PayConfig getMasked(String channel) {
        PayConfig cfg = getRaw(channel);
        maskInPlace(cfg);
        return cfg;
    }

    /**
     * 超管保存配置。对于值为 MASK 或空的敏感字段，保留数据库原值（避免脱敏回显把密钥清空）。
     * 保存后调用方负责触发对应支付服务 reload。
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(String channel, PayConfig incoming, String operator) {
        PayConfig existing = getRaw(channel);
        incoming.setChannel(channel);
        // 敏感字段：前端回传 MASK 表示"未改动"，保留原值
        mergeSensitive(incoming, existing);

        incoming.setUpdateBy(operator);
        incoming.setUpdateTime(java.time.LocalDateTime.now()); // 显式刷新审计时间戳（不依赖 MetaObjectHandler 自动填充）
        if (existing.getId() != null) {
            incoming.setId(existing.getId());
            mapper.updateById(incoming);
        } else {
            mapper.insert(incoming);
        }
        log.info("支付配置已更新: channel={}, enabled={}, by={}", channel, incoming.getEnabled(), operator);
    }

    private void mergeSensitive(PayConfig incoming, PayConfig existing) {
        if (WECHAT.equals(incoming.getChannel())) {
            if (isMaskOrBlank(incoming.getWxApiV3Key()))   incoming.setWxApiV3Key(existing.getWxApiV3Key());
            if (isMaskOrBlank(incoming.getWxPrivateKey())) incoming.setWxPrivateKey(existing.getWxPrivateKey());
        }
        if (ALIPAY.equals(incoming.getChannel())) {
            if (isMaskOrBlank(incoming.getAliPrivateKey())) incoming.setAliPrivateKey(existing.getAliPrivateKey());
            if (isMaskOrBlank(incoming.getAliPublicKey()))  incoming.setAliPublicKey(existing.getAliPublicKey());
        }
    }

    private void maskInPlace(PayConfig cfg) {
        if (hasText(cfg.getWxApiV3Key()))   cfg.setWxApiV3Key(MASK);
        if (hasText(cfg.getWxPrivateKey())) cfg.setWxPrivateKey(MASK);
        if (hasText(cfg.getAliPrivateKey())) cfg.setAliPrivateKey(MASK);
        if (hasText(cfg.getAliPublicKey()))  cfg.setAliPublicKey(MASK);
    }

    private boolean isMaskOrBlank(String s) {
        return s == null || s.isBlank() || MASK.equals(s);
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
