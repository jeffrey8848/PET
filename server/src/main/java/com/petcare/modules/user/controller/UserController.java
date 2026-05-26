package com.petcare.modules.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.common.result.Result;
import com.petcare.modules.user.entity.User;
import com.petcare.modules.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器，处理用户登录、查询用户信息、更新用户信息、绑定角色等HTTP请求
 */
@RestController
@RequiredArgsConstructor
public class UserController {

    /** 用户业务逻辑服务 */
    private final UserService userService;

    /**
     * 用户登录接口，通过微信code完成登录
     *
     * @param body 请求体，包含微信登录凭证code
     * @return 包含token和userInfo的Result
     */
    @PostMapping("/api/auth/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        Map<String, Object> data = userService.login(code);
        return Result.success(data);
    }

    /**
     * 获取当前登录用户信息
     *
     * @param request HTTP请求，从中获取userId属性
     * @return 用户信息Result
     */
    @GetMapping("/api/user/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 更新当前登录用户的基本信息
     *
     * @param request HTTP请求，从中获取userId属性
     * @param body    请求体，包含nickname、avatar、phone字段
     * @return 操作结果Result
     */
    @PutMapping("/api/user/info")
    public Result<Void> updateUserInfo(HttpServletRequest request, @RequestBody Map<String, String> body) {
        Long userId = (Long) request.getAttribute("userId");
        String nickname = body.get("nickname");
        String avatar = body.get("avatar");
        String phone = body.get("phone");
        userService.updateUserInfo(userId, nickname, avatar, phone);
        return Result.success();
    }

    /**
     * 绑定当前登录用户的角色
     *
     * @param request HTTP请求，从中获取userId属性
     * @param body    请求体，包含role字段
     * @return 操作结果Result
     */
    @PostMapping("/api/user/role")
    public Result<Void> bindRole(HttpServletRequest request, @RequestBody Map<String, Integer> body) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = body.get("role");
        userService.bindRole(userId, role);
        return Result.success();
    }
}
