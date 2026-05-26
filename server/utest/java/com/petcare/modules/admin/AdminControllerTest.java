package com.petcare.modules.admin;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.enums.UserRole;
import com.petcare.common.exception.BizException;
import com.petcare.common.util.RedisUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.admin.controller.AdminController;
import com.petcare.modules.order.entity.Order;
import com.petcare.modules.order.entity.Sitter;
import com.petcare.modules.order.mapper.OrderMapper;
import com.petcare.modules.order.mapper.SitterMapper;
import com.petcare.modules.user.entity.User;
import com.petcare.modules.user.mapper.UserMapper;
import com.petcare.modules.video.entity.VideoRecord;
import com.petcare.modules.video.mapper.VideoRecordMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 管理后台控制器单元测试
 */
@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    /** 被测用户Mapper */
    @Mock
    private UserMapper userMapper;

    /** 被测订单Mapper */
    @Mock
    private OrderMapper orderMapper;

    /** 被测陪护员Mapper */
    @Mock
    private SitterMapper sitterMapper;

    /** 被测视频记录Mapper */
    @Mock
    private VideoRecordMapper videoRecordMapper;

    /** Redis工具Mock */
    @Mock
    private RedisUtil redisUtil;

    /** 应用配置Mock */
    @Mock
    private PetCareConfig petCareConfig;

    /** 被测管理后台控制器实例 */
    @InjectMocks
    private AdminController adminController;

    /**
     * 构造Mock请求对象，设置指定角色属性
     *
     * @param role 用户角色码
     * @return 带角色属性的Mock请求
     */
    private HttpServletRequest mockRequest(Integer role) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getAttribute("role")).thenReturn(role);
        return request;
    }

    /**
     * 测试管理员登录 - 正确的用户名密码应返回token并存入Redis
     */
    @Test
    void testAdminLogin() {
        PetCareConfig.AdminConfig adminConfig = new PetCareConfig.AdminConfig();
        adminConfig.setUsername("admin");
        adminConfig.setPassword("admin123");
        PetCareConfig.SessionConfig sessionConfig = new PetCareConfig.SessionConfig();
        when(petCareConfig.getAdmin()).thenReturn(adminConfig);
        when(petCareConfig.getSession()).thenReturn(sessionConfig);

        Map<String, String> body = Map.of("username", "admin", "password", "admin123");
        var result = adminController.login(body);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        assertNotNull(result.getData());
        assertTrue(result.getData().containsKey("token"));
        verify(redisUtil).set(anyString(), any(), anyLong(), any(TimeUnit.class));
    }

    /**
     * 测试分页查询用户列表 - 管理员应能获取分页用户数据
     */
    @Test
    void testListUsers() {
        HttpServletRequest request = mockRequest(UserRole.ADMIN.getCode());
        when(userMapper.selectPage(any(Page.class), any())).thenReturn(new Page<>());

        var result = adminController.listUsers(request, 1, 10);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        verify(userMapper).selectPage(any(Page.class), any());
    }

    /**
     * 测试封禁用户 - 管理员应能成功封禁指定用户
     */
    @Test
    void testBanUser() {
        HttpServletRequest request = mockRequest(UserRole.ADMIN.getCode());
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        var result = adminController.banUser(request, 1L);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        verify(userMapper).updateById(any(User.class));
    }

    /**
     * 测试审核陪护员 - 管理员应能成功审核陪护员资质
     */
    @Test
    void testAuditSitter() {
        HttpServletRequest request = mockRequest(UserRole.ADMIN.getCode());
        when(sitterMapper.updateById(any(Sitter.class))).thenReturn(1);

        Map<String, Integer> body = Map.of("status", 1);
        var result = adminController.auditSitter(request, 1L, body);

        assertNotNull(result);
        assertEquals(0, result.getCode());
        verify(sitterMapper).updateById(any(Sitter.class));
    }
}
