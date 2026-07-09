package com.questcert.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import org.springframework.web.method.HandlerTypePredicate;

import java.io.IOException;

/**
 * Web MVC 统一配置：
 * 1. 为所有 @RestController 统一加 /api 前缀（替代原 server.servlet.context-path=/api），
 *    使静态资源可走根路径、API 走 /api，实现单进程同时提供前端页面 + API。
 * 2. SPA 前端路由支持：将所有非 API、非静态资源的请求转发到 index.html。
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    /**
     * 给所有 REST 接口统一加 /api 前缀。静态资源（由 ResourceHttpRequestHandler 处理，
     * 非 @RestController）不受影响，仍走根路径。
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api",
                HandlerTypePredicate.forAnnotation(RestController.class));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        // 已存在的静态文件（含 assets/*、favicon 等）直接返回
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        // 只有前端 history 路由才 fallback 到 index.html。
                        // 判定：路径中不能含 "." （静态资源都带后缀），且必须像前端页面路径。
                        // API 未命中的、assets/ 下缺失的资源，一律不 fallback，让 DispatcherServlet 返回 404。
                        String path = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
                        if (path.startsWith("api/") || path.startsWith("assets/") || path.contains(".")) {
                            return null;
                        }
                        // 前端路由：/login /admin-login /dashboard 等无扩展名路径 → SPA fallback
                        return new ClassPathResource("/static/index.html");
                    }
                });
    }
}
