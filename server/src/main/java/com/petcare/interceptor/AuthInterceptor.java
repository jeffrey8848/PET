package com.petcare.interceptor;

import com.petcare.common.constant.RedisConstants;
import com.petcare.common.enums.UserRole;
import com.petcare.common.result.Result;
import com.petcare.common.result.ResultCode;
import com.petcare.config.PetCareConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * 认证拦截器，基于Redis中的会话信息校验用户登录状态，并将userId和role注入请求属性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    /** Redis模板实例 */
    private final RedisTemplate<String, Object> redisTemplate;

    /** 宠伴行平台配置 */
    private final PetCareConfig petCareConfig;

    /** JSON序列化工具 */
    private final ObjectMapper objectMapper;

    /**
     * 前置处理：从请求头获取Token，校验Redis会话，将userId和role设置到请求属性中
     * @param request  HTTP请求
     * @param response HTTP响应
     * @param handler  处理器
     * @return true表示放行，false表示拦截
     * @throws Exception 处理异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            writeUnauthorized(response);
            return false;
        }

        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        String key = petCareConfig.getSession().getTokenPrefix() + token;
        Object sessionObj = redisTemplate.opsForValue().get(key);
        if (sessionObj == null) {
            writeUnauthorized(response);
            return false;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> session = objectMapper.convertValue(sessionObj, Map.class);
        Long userId = ((Number) session.get("userId")).longValue();
        Integer role = ((Number) session.get("role")).intValue();

        request.setAttribute("userId", userId);
        request.setAttribute("role", role);
        return true;
    }

    /**
     * 向响应中写入未认证（401）的JSON错误信息
     * @param response HTTP响应
     * @throws Exception 写入异常
     */
    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        Result<Void> result = Result.fail(ResultCode.UNAUTHORIZED);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
