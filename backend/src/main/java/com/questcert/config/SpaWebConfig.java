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
import java.util.Set;

/**
 * Web MVC 统一配置：
 * 1. 为所有 @RestController 统一加 /api 前缀（替代原 server.servlet.context-path=/api），
 *    使静态资源可走根路径、API 走 /api，实现单进程同时提供前端页面 + API。
 * 2. SPA 前端路由支持：将所有非 API、非静态资源的请求转发到 index.html。
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    /** SPA fallback 兜底文件（应用启动后其存在性由构建流程保证）。 */
    private static final ClassPathResource INDEX_HTML = new ClassPathResource("/static/index.html");

    /**
     * 已知的静态资源扩展名白名单：只有以这些后缀结尾的请求才会被视为"静态文件请求"，
     * 请求的文件不存在时返回 null（让 DispatcherServlet 走 404），不做 SPA fallback。
     * 用扩展名白名单而非 contains(".")，避免误杀 /exam/2024.1、/course/java.se 这类带点号
     * 的前端路由（Claude review 命中的真实缺陷）。
     */
    private static final Set<String> STATIC_EXTENSIONS = Set.of(
            ".js", ".css", ".map",
            ".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg", ".ico",
            ".woff", ".woff2", ".ttf", ".eot", ".otf",
            ".mp3", ".mp4", ".webm", ".ogg", ".wav",
            ".pdf", ".zip", ".gz",
            ".json", ".xml", ".txt", ".webmanifest"
    );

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
                        // 1) 已存在的静态文件（含 assets/*、favicon 等）直接返回
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        // 归一化：Spring 可能传入不带/带前导斜杠，两种都兼容
                        String path = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
                        // 2) API 未命中 —— 交给 DispatcherServlet 返回 404 JSON，不能吞成 index.html
                        if (path.startsWith("api/")) {
                            return null;
                        }
                        // 3) assets/ 下缺失的资源必然是构建产物问题，不 fallback，让 404 直接暴露
                        if (path.startsWith("assets/")) {
                            return null;
                        }
                        // 4) 带已知静态扩展名但文件不存在 —— 也不 fallback（避免把 favicon/robots.txt 变 HTML）
                        int dot = path.lastIndexOf('.');
                        if (dot >= 0) {
                            String ext = path.substring(dot).toLowerCase();
                            if (STATIC_EXTENSIONS.contains(ext)) {
                                return null;
                            }
                        }
                        // 5) 其余为前端 history 路由（/login /admin-login /exam/2024.1 /course/java.se），
                        //    fallback 到 index.html
                        if (INDEX_HTML.exists()) {
                            return INDEX_HTML;
                        }
                        // 构建异常：static/index.html 缺失，让 Spring 返回 404 而非空 Resource
                        return null;
                    }
                });
    }
}
