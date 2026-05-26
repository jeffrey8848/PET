package com.petcare.modules.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.enums.UserRole;
import com.petcare.common.exception.BizException;
import com.petcare.common.result.Result;
import com.petcare.common.result.ResultCode;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.entity.Sitter;
import com.petcare.modules.order.mapper.OrderMapper;
import com.petcare.modules.order.mapper.SitterMapper;
import com.petcare.modules.user.entity.User;
import com.petcare.modules.user.mapper.UserMapper;
import com.petcare.modules.video.entity.VideoRecord;
import com.petcare.modules.video.mapper.VideoRecordMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 管理员控制器，提供管理员登录、用户管理、陪护师审核、订单查询、
 * 视频管理和财务结算等后台管理REST接口。
 * 基础路径：/api/admin
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    /** 用户Mapper，用于用户数据操作 */
    private final UserMapper userMapper;

    /** 订单Mapper，用于订单数据操作 */
    private final OrderMapper orderMapper;

    /** 陪护师Mapper，用于陪护师数据操作 */
    private final SitterMapper sitterMapper;

    /** 视频记录Mapper，用于视频数据操作 */
    private final VideoRecordMapper videoRecordMapper;

    /** Redis工具类，用于会话管理 */
    private final RedisUtil redisUtil;

    /** 应用配置，包含管理员账号和会话配置 */
    private final PetCareConfig petCareConfig;

    /**
     * 校验当前请求是否具有管理员权限，若无则抛出禁止访问异常。
     *
     * @param request HTTP请求，从中获取用户角色
     * @throws BizException 若无管理员权限
     */
    private void checkAdmin(HttpServletRequest request) {
        Integer role = (Integer) request.getAttribute("role");
        if (role == null || role != UserRole.ADMIN.getCode()) {
            throw new BizException(ResultCode.FORBIDDEN.getCode(), "无管理员权限");
        }
    }

    /**
     * 管理员登录接口，校验用户名密码后将管理员会话信息存入Redis并返回Token。
     *
     * @param body 请求体，包含username和password
     * @return 登录成功后返回包含token的Map
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (!petCareConfig.getAdmin().getUsername().equals(username)
                || !petCareConfig.getAdmin().getPassword().equals(password)) {
            return Result.fail("用户名或密码错误");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> session = new HashMap<>();
        session.put("userId", 0L);
        session.put("role", UserRole.ADMIN.getCode());
        String key = petCareConfig.getSession().getTokenPrefix() + token;
        redisUtil.set(key, session, petCareConfig.getSession().getTimeout(), TimeUnit.SECONDS);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }

    /**
     * 分页查询用户列表。
     *
     * @param request HTTP请求，校验管理员权限
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页用户列表
     */
    @GetMapping("/user/list")
    public Result<IPage<User>> listUsers(HttpServletRequest request,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        IPage<User> result = userMapper.selectPage(new Page<>(page, size), null);
        return Result.success(result);
    }

    /**
     * 封禁指定用户，将其状态设置为0（禁用）。
     *
     * @param request HTTP请求，校验管理员权限
     * @param id      用户ID，路径参数
     * @return 操作结果
     */
    @PostMapping("/user/ban/{id}")
    public Result<Void> banUser(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        User user = new User();
        user.setId(id);
        user.setStatus(0);
        userMapper.updateById(user);
        return Result.success();
    }

    /**
     * 分页查询陪护师列表。
     *
     * @param request HTTP请求，校验管理员权限
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页陪护师列表
     */
    @GetMapping("/sitter/list")
    public Result<IPage<Sitter>> listSitters(HttpServletRequest request,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        IPage<Sitter> result = sitterMapper.selectPage(new Page<>(page, size), null);
        return Result.success(result);
    }

    /**
     * 审核陪护师，更新其审核状态。
     *
     * @param request HTTP请求，校验管理员权限
     * @param id      陪护师ID，路径参数
     * @param body    请求体，包含status（审核状态）
     * @return 操作结果
     */
    @PostMapping("/sitter/audit/{id}")
    public Result<Void> auditSitter(HttpServletRequest request, @PathVariable Long id,
                                     @RequestBody Map<String, Integer> body) {
        checkAdmin(request);
        Integer status = body.get("status");
        Sitter sitter = new Sitter();
        sitter.setId(id);
        sitter.setStatus(status);
        sitterMapper.updateById(sitter);
        return Result.success();
    }

    /**
     * 分页查询订单列表。
     *
     * @param request HTTP请求，校验管理员权限
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页订单列表
     */
    @GetMapping("/order/list")
    public Result<IPage<Order>> listOrders(HttpServletRequest request,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        IPage<Order> result = orderMapper.selectPage(new Page<>(page, size), null);
        return Result.success(result);
    }

    /**
     * 分页查询视频记录列表。
     *
     * @param request HTTP请求，校验管理员权限
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页视频记录列表
     */
    @GetMapping("/video/list")
    public Result<IPage<VideoRecord>> listVideos(HttpServletRequest request,
                                                  @RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        IPage<VideoRecord> result = videoRecordMapper.selectPage(new Page<>(page, size), null);
        return Result.success(result);
    }

    /**
     * 根据视频记录ID删除视频记录。
     *
     * @param request HTTP请求，校验管理员权限
     * @param id      视频记录ID，路径参数
     * @return 操作结果
     */
    @DeleteMapping("/video/{id}")
    public Result<Void> deleteVideo(HttpServletRequest request, @PathVariable Long id) {
        checkAdmin(request);
        videoRecordMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 分页查询财务结算列表，仅查询已完成（状态5）的订单，按更新时间降序排列。
     *
     * @param request HTTP请求，校验管理员权限
     * @param page    页码，默认1
     * @param size    每页大小，默认10
     * @return 分页已结算订单列表
     */
    @GetMapping("/finance/list")
    public Result<IPage<Order>> listFinance(HttpServletRequest request,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size) {
        checkAdmin(request);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getStatus, 5).orderByDesc(Order::getUpdateTime);
        IPage<Order> result = orderMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(result);
    }

    /**
     * 财务提现操作，将指定订单状态更新为已结算（状态5）。
     *
     * @param request HTTP请求，校验管理员权限
     * @param body    请求体，包含orderId（订单ID）
     * @return 操作结果
     * @throws BizException 若订单不存在
     */
    @PostMapping("/finance/withdraw")
    public Result<Void> withdraw(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        checkAdmin(request);
        Long orderId = Long.valueOf(body.get("orderId").toString());
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        order.setStatus(5);
        orderMapper.updateById(order);
        return Result.success();
    }
}
