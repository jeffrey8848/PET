package com.petcare.modules.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.common.result.Result;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 订单控制器，提供订单的创建、接单、服务流转、取消及查询等REST API接口
 */
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    /**
     * 订单服务实例
     */
    private final OrderService orderService;

    /**
     * 创建订单接口
     *
     * @param request HTTP请求，用于获取当前登录用户ID
     * @param body    请求体，包含petId、serviceType、serviceTime、address、amount
     * @return 创建成功的订单对象
     */
    @PostMapping("/create")
    public Result<Order> create(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long userId = (Long) request.getAttribute("userId");
        Long petId = Long.valueOf(body.get("petId").toString());
        Integer serviceType = (Integer) body.get("serviceType");
        LocalDateTime serviceTime = LocalDateTime.parse(body.get("serviceTime").toString());
        String address = (String) body.get("address");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        Order order = orderService.createOrder(userId, petId, serviceType, serviceTime, address, amount);
        return Result.success(order);
    }

    /**
     * 看护师接单接口
     *
     * @param request HTTP请求，用于获取当前登录看护师ID
     * @param id      订单ID（路径参数）
     * @return 接单成功后的订单对象
     */
    @PostMapping("/accept/{id}")
    public Result<Order> accept(HttpServletRequest request, @PathVariable Long id) {
        Long sitterId = (Long) request.getAttribute("userId");
        Order order = orderService.acceptOrder(sitterId, id);
        return Result.success(order);
    }

    /**
     * 开始服务接口
     *
     * @param request HTTP请求，用于获取当前登录看护师ID
     * @param id      订单ID（路径参数）
     * @return 状态更新后的订单对象
     */
    @PostMapping("/start/{id}")
    public Result<Order> start(HttpServletRequest request, @PathVariable Long id) {
        Long sitterId = (Long) request.getAttribute("userId");
        Order order = orderService.startService(sitterId, id);
        return Result.success(order);
    }

    /**
     * 完成服务接口
     *
     * @param request HTTP请求，用于获取当前登录看护师ID
     * @param id      订单ID（路径参数）
     * @return 状态更新后的订单对象
     */
    @PostMapping("/finish/{id}")
    public Result<Order> finish(HttpServletRequest request, @PathVariable Long id) {
        Long sitterId = (Long) request.getAttribute("userId");
        Order order = orderService.finishService(sitterId, id);
        return Result.success(order);
    }

    /**
     * 用户取消订单接口
     *
     * @param request HTTP请求，用于获取当前登录用户ID
     * @param id      订单ID（路径参数）
     * @return 取消后的订单对象
     */
    @PostMapping("/cancel/{id}")
    public Result<Order> cancel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = orderService.cancelOrder(userId, id);
        return Result.success(order);
    }

    /**
     * 查询订单详情接口
     *
     * @param id 订单ID（路径参数）
     * @return 订单对象
     */
    @GetMapping("/detail/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return Result.success(order);
    }

    /**
     * 查询当前用户的订单列表接口
     *
     * @param request HTTP请求，用于获取当前登录用户ID
     * @param page    当前页码，默认1
     * @param size    每页条数，默认10
     * @return 分页订单结果
     */
    @GetMapping("/my")
    public Result<IPage<Order>> myOrders(HttpServletRequest request,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<Order> result = orderService.listByUserId(userId, page, size);
        return Result.success(result);
    }

    /**
     * 查询当前看护师的订单列表接口
     *
     * @param request HTTP请求，用于获取当前登录看护师ID
     * @param page    当前页码，默认1
     * @param size    每页条数，默认10
     * @return 分页订单结果
     */
    @GetMapping("/sitter")
    public Result<IPage<Order>> sitterOrders(HttpServletRequest request,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        Long sitterId = (Long) request.getAttribute("userId");
        IPage<Order> result = orderService.listBySitterId(sitterId, page, size);
        return Result.success(result);
    }

    /**
     * 接单大厅接口，查询待接单的订单列表
     *
     * @param page 当前页码，默认1
     * @param size 每页条数，默认10
     * @return 分页订单结果
     */
    @GetMapping("/hall")
    public Result<IPage<Order>> hall(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        IPage<Order> result = orderService.listWaitAccept(page, size);
        return Result.success(result);
    }
}
