package com.petcare.modules.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petcare.common.util.RedisUtil;
import com.petcare.common.util.WxUtil;
import com.petcare.config.PetCareConfig;
import com.petcare.modules.user.entity.User;
import com.petcare.modules.user.mapper.UserMapper;
import com.petcare.modules.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户业务逻辑实现类，处理用户登录、查询、更新、封禁等核心业务
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /** 用户数据访问Mapper */
    private final UserMapper userMapper;

    /** 微信工具类，用于code2Session等微信接口调用 */
    private final WxUtil wxUtil;

    /** Redis工具类，用于缓存token会话信息 */
    private final RedisUtil redisUtil;

    /** 应用配置类，获取会话相关配置 */
    private final PetCareConfig petCareConfig;

    /**
     * 用户登录，通过微信code换取openid，自动注册新用户，生成token存入Redis
     *
     * @param code 微信小程序登录凭证code
     * @return 包含token和userInfo的Map
     */
    @Override
    public Map<String, Object> login(String code) {
        String openid = wxUtil.code2Session(code);
        User user = getUserByOpenid(openid);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setRole(0);
            user.setStatus(1);
            userMapper.insert(user);
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("user is banned");
        }
        String token = UUID.randomUUID().toString().replace("-", "");
        Map<String, Object> session = new HashMap<>();
        session.put("userId", user.getId());
        session.put("role", user.getRole());
        String key = petCareConfig.getSession().getTokenPrefix() + token;
        redisUtil.set(key, session, petCareConfig.getSession().getTimeout(), TimeUnit.SECONDS);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        return result;
    }

    /**
     * 根据用户ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体对象
     */
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * 更新用户基本信息（昵称、头像、手机号）
     *
     * @param id       用户ID
     * @param nickname 昵称
     * @param avatar   头像URL
     * @param phone    手机号
     */
    @Override
    public void updateUserInfo(Long id, String nickname, String avatar, String phone) {
        User user = new User();
        user.setId(id);
        user.setNickname(nickname);
        user.setAvatar(avatar);
        user.setPhone(phone);
        userMapper.updateById(user);
    }

    /**
     * 绑定用户角色
     *
     * @param id   用户ID
     * @param role 角色值
     */
    @Override
    public void bindRole(Long id, Integer role) {
        User user = new User();
        user.setId(id);
        user.setRole(role);
        userMapper.updateById(user);
    }

    /**
     * 根据微信openid查询用户
     *
     * @param openid 微信openid
     * @return 用户实体对象，不存在则返回null
     */
    @Override
    public User getUserByOpenid(String openid) {
        return userMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                .eq(User::getOpenid, openid));
    }

    /**
     * 封禁用户，将状态设为0
     *
     * @param id 用户ID
     */
    @Override
    public void banUser(Long id) {
        User user = new User();
        user.setId(id);
        user.setStatus(0);
        userMapper.updateById(user);
    }

    /**
     * 分页查询用户列表
     *
     * @param page 当前页码
     * @param size 每页条数
     * @return 分页结果对象
     */
    @Override
    public IPage<User> listUsers(int page, int size) {
        return userMapper.selectPage(new Page<>(page, size), null);
    }
}
