package com.questcert.modules.mini.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.questcert.common.exception.BusinessException;
import com.questcert.common.result.ResultCode;
import com.questcert.config.security.JwtUtils;
import com.questcert.modules.mini.dto.MiniBindDTO;
import com.questcert.modules.mini.dto.MiniLoginDTO;
import com.questcert.modules.system.entity.SysUser;
import com.questcert.modules.system.entity.SysUserRole;
import com.questcert.modules.system.mapper.SysRoleMapper;
import com.questcert.modules.system.mapper.SysUserMapper;
import com.questcert.modules.system.mapper.SysUserRoleMapper;
import com.questcert.modules.system.vo.LoginVO;
import com.questcert.modules.system.vo.UserInfoVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MiniAppService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;

    @Value("${wechat.mini.app-id:}")
    private String appId;

    @Value("${wechat.mini.app-secret:}")
    private String appSecret;

    /**
     * 小程序登录（通过 openid 匹配已绑定用户）
     */
    public LoginVO miniLogin(MiniLoginDTO dto) {
        String openId = getOpenId(dto.getCode());

        // 查找已绑定该 openid 的用户（openid 存在 avatar 字段复用，生产建议加 openid 字段）
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getAvatar, "mini:" + openId));

        if (user == null) {
            // 未绑定，返回 openid 让前端引导注册绑定
            throw new BusinessException(40200, "未绑定账号，请先注册");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpiration());
        UserInfoVO info = new UserInfoVO();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setNickname(user.getNickname());
        info.setRoles(roles);
        vo.setUserInfo(info);
        return vo;
    }

    /**
     * 小程序注册并绑定微信
     */
    @Transactional
    public LoginVO miniRegisterAndBind(MiniBindDTO dto) {
        String openId = getOpenId(dto.getCode());

        // 检查 openid 是否已绑定
        SysUser existing = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getAvatar, "mini:" + openId));
        if (existing != null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该微信已绑定其他账号");
        }

        // 检查用户名是否存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名已存在");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setAvatar("mini:" + openId); // 绑定 openid
        user.setStatus(1);
        user.setLoginFailCount(0);
        userMapper.insert(user);

        // 分配 STUDENT 角色
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(4L);
        userRoleMapper.insert(userRole);

        // 返回 token
        List<String> roles = List.of("STUDENT");
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), roles);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setExpiresIn(jwtUtils.getExpiration());
        UserInfoVO info = new UserInfoVO();
        info.setId(user.getId());
        info.setUsername(user.getUsername());
        info.setNickname(user.getNickname());
        info.setRoles(roles);
        vo.setUserInfo(info);
        return vo;
    }

    /**
     * 调用微信 code2session 获取 openid
     */
    private String getOpenId(String code) {
        if (appId == null || appId.isBlank() || appSecret == null || appSecret.isBlank()) {
            // 开发环境：code 直接当 openid 使用
            log.warn("微信小程序未配置 appId/appSecret，使用 code 作为 openId（仅限开发）");
            return code;
        }

        try {
            String url = String.format(
                    "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                    appId, appSecret, code);
            RestTemplate restTemplate = new RestTemplate();
            String response = restTemplate.getForObject(url, String.class);
            JsonNode json = objectMapper.readTree(response);

            if (json.has("openid")) {
                return json.get("openid").asText();
            } else {
                String errMsg = json.has("errmsg") ? json.get("errmsg").asText() : "未知错误";
                throw new BusinessException(ResultCode.BAD_REQUEST, "微信登录失败: " + errMsg);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信 code2session 调用失败", e);
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "微信登录服务异常");
        }
    }
}
