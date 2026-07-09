package com.questcert.modules.payment.controller;

import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.Result;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.OperationLog;
import com.questcert.config.security.RequireRole;
import com.questcert.config.security.SecurityUtils;
import com.questcert.modules.payment.entity.PayConfig;
import com.questcert.modules.payment.service.AlipayService;
import com.questcert.modules.payment.service.PayConfigService;
import com.questcert.modules.payment.service.WechatPayService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 支付渠道配置管理（仅超级管理员）。
 * 读取时敏感字段脱敏；保存后触发对应支付服务运行时重载，无需重启。
 */
@RestController
@RequestMapping("/admin/pay-config")
@RequiredArgsConstructor
@RequireRole({"SUPER_ADMIN"})
public class PayConfigController {

    private final PayConfigService payConfigService;
    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;

    /** 读取微信配置（脱敏） */
    @GetMapping("/wechat")
    @RequireRole({"SUPER_ADMIN"})
    public Result<PayConfig> getWechat() {
        return Result.success(payConfigService.getMasked(PayConfigService.WECHAT));
    }

    /** 读取支付宝配置（脱敏） */
    @GetMapping("/alipay")
    @RequireRole({"SUPER_ADMIN"})
    public Result<PayConfig> getAlipay() {
        return Result.success(payConfigService.getMasked(PayConfigService.ALIPAY));
    }

    /** 保存微信配置并重载 */
    @PutMapping("/wechat")
    @RequireRole({"SUPER_ADMIN"})
    @OperationLog("配置微信支付")
    public Result<Void> saveWechat(@RequestBody PayConfig cfg) {
        payConfigService.save(PayConfigService.WECHAT, cfg, SecurityUtils.getCurrentUsername());
        wechatPayService.reload();
        return Result.success();
    }

    /** 保存支付宝配置并重载 */
    @PutMapping("/alipay")
    @RequireRole({"SUPER_ADMIN"})
    @OperationLog("配置支付宝支付")
    public Result<Void> saveAlipay(@RequestBody PayConfig cfg) {
        payConfigService.save(PayConfigService.ALIPAY, cfg, SecurityUtils.getCurrentUsername());
        alipayService.reload();
        return Result.success();
    }

    /** 查询两个渠道当前生效状态（是否已成功初始化 SDK） */
    @GetMapping("/status")
    @RequireRole({"SUPER_ADMIN"})
    public Result<StatusVO> status() {
        StatusVO vo = new StatusVO();
        vo.setWechatEnabled(wechatPayService.isEnabled());
        vo.setAlipayEnabled(alipayService.isEnabled());
        return Result.success(vo);
    }

    @lombok.Data
    public static class StatusVO {
        private boolean wechatEnabled;
        private boolean alipayEnabled;
    }
}
