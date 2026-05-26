package com.petcare.modules.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.util.RedisUtil;
import com.petcare.common.util.WxUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.user.entity.User;
import com.petcare.modules.user.mapper.UserMapper;
import com.petcare.modules.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    /** 被测用户Mapper */
    @Mock
    private UserMapper userMapper;

    /** 微信工具Mock */
    @Mock
    private WxUtil wxUtil;

    /** Redis工具Mock */
    @Mock
    private RedisUtil redisUtil;

    /** 应用配置Mock */
    @Mock
    private PetCareConfig petCareConfig;

    /** 被测用户服务实例 */
    @InjectMocks
    private UserServiceImpl userService;

    /** 会话配置 */
    private PetCareConfig.SessionConfig sessionConfig;

    /**
     * 初始化会话配置
     */
    @BeforeEach
    void setUp() {
        sessionConfig = new PetCareConfig.SessionConfig();
        when(petCareConfig.getSession()).thenReturn(sessionConfig);
    }

    /**
     * 测试新用户登录 - 首次登录应自动注册并返回token和用户信息
     */
    @Test
    void testLogin_NewUser() {
        when(wxUtil.code2Session("testCode")).thenReturn("testOpenid");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return 1;
        });

        Map<String, Object> result = userService.login("testCode");

        assertNotNull(result);
        assertNotNull(result.get("token"));
        assertNotNull(result.get("userInfo"));
        verify(redisUtil).set(anyString(), any(), anyLong(), any());
    }

    /**
     * 测试已有用户登录 - 应直接返回token和用户信息，不重复插入
     */
    @Test
    void testLogin_ExistUser() {
        User existUser = new User();
        existUser.setId(1L);
        existUser.setOpenid("testOpenid");
        existUser.setRole(0);
        existUser.setStatus(1);

        when(wxUtil.code2Session("testCode")).thenReturn("testOpenid");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existUser);

        Map<String, Object> result = userService.login("testCode");

        assertNotNull(result);
        assertNotNull(result.get("token"));
        User userInfo = (User) result.get("userInfo");
        assertEquals(1L, userInfo.getId());
        verify(userMapper, never()).insert(any());
    }

    /**
     * 测试根据ID查询用户 - 应返回对应的用户信息
     */
    @Test
    void testGetUserById() {
        User user = new User();
        user.setId(1L);
        user.setNickname("test");
        when(userMapper.selectById(1L)).thenReturn(user);

        User result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("test", result.getNickname());
    }

    /**
     * 测试更新用户信息 - 应正确设置昵称、头像和手机号后更新
     */
    @Test
    void testUpdateUserInfo() {
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        userService.updateUserInfo(1L, "newName", "newAvatar", "newPhone");

        verify(userMapper).updateById(argThat(user ->
                user.getId().equals(1L) &&
                "newName".equals(user.getNickname()) &&
                "newAvatar".equals(user.getAvatar()) &&
                "newPhone".equals(user.getPhone())
        ));
    }

    /**
     * 测试绑定用户角色 - 应正确设置指定角色后更新
     */
    @Test
    void testBindRole() {
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        userService.bindRole(1L, 1);

        verify(userMapper).updateById(argThat(user ->
                user.getId().equals(1L) && user.getRole().equals(1)
        ));
    }

    /**
     * 测试封禁用户 - 应将用户状态设置为0（禁用）后更新
     */
    @Test
    void testBanUser() {
        when(userMapper.updateById(any(User.class))).thenReturn(1);

        userService.banUser(1L);

        verify(userMapper).updateById(argThat(user ->
                user.getId().equals(1L) && user.getStatus().equals(0)
        ));
    }
}
