package com.questcert.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.questcert.common.result.Result;
import com.questcert.common.result.ResultCode;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final ObjectMapper objectMapper;

    /**
     * 匿名可访问的 API 路径白名单（其余 /api/** 必须携带有效 JWT）。
     * 抽为常量便于维护和 review。
     */
    private static final String[] PERMIT_ALL_API = {
            "/api/auth/login",
            "/api/auth/admin-login",
            "/api/auth/register",
            "/api/auth/captcha",
            "/api/auth/captcha/required",
            "/api/health",
            // 支付回调（第三方无法带我们的 token；PayNotifyController 内部必须做签名/证书验签）
            "/api/payment/notify/**",
            // 小程序仅"登录/注册"对未认证开放，其余 mini 接口
            // （/mini/user/**、/mini/exams/**、/mini/records/**、/mini/my/**）
            // 都涉及考生数据/考试作答/支付，必须走 authenticated()。
            // 严禁改回整个 /api/mini/** permitAll —— 那等于匿名可拉用户信息、启动/提交考试。
            "/api/mini/login",
            "/api/mini/register",
            // Swagger UI / OpenAPI 文档
            // TODO(prod): 生产 profile 应关闭或加认证，避免信息泄露
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui.html"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                // 启用 CORS：由容器内的 CorsFilter Bean（CorsConfig）提供配置，
                // Security 挂上后 OPTIONS 预检不会被授权规则拦截。
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // API 白名单（登录/注册/验证码/健康/支付回调/小程序登录/文档）
                        .requestMatchers(PERMIT_ALL_API).permitAll()
                        // 其余 API 必须认证（包含 /api/mini/user/**、/api/mini/exams/**、
                        // /api/mini/records/** 等敏感接口 —— 匿名不得访问）
                        .requestMatchers("/api/**").authenticated()
                        // 非 /api 的一切（前端页面、SPA history 路由、静态资源）放行，
                        // 由前端 router + JWT 在 API 层把关，页面本身公开
                        .anyRequest().permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.getWriter().write(objectMapper.writeValueAsString(
                                    Result.error(ResultCode.UNAUTHORIZED)));
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setContentType("application/json;charset=UTF-8");
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.getWriter().write(objectMapper.writeValueAsString(
                                    Result.error(ResultCode.FORBIDDEN)));
                        })
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // strength=12：显式提高哈希计算成本，增大离线爆破难度（默认 10）
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
