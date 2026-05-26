package com.petcare.config;

import com.petcare.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类，注册认证拦截器并配置拦截/排除路径
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 认证拦截器 */
    private final AuthInterceptor authInterceptor;

    /**
     * 构造方法，注入认证拦截器
     * @param authInterceptor 认证拦截器
     */
    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /**
     * 添加拦截器，拦截所有路径，排除认证、支付回调、错误页和Swagger相关路径
     * @param registry 拦截器注册表
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/auth/**",
                        "/api/admin/login",
                        "/api/pay/notify/**",
                        "/error",
                        "/swagger-ui/**",
                        "/v3/api-docs/**"
                );
    }
}
