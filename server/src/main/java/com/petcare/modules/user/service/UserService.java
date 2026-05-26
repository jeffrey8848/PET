package com.petcare.modules.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.petcare.modules.user.entity.User;

import java.util.Map;

/**
 * 用户业务逻辑接口，定义用户登录、查询、更新、封禁等操作
 */
public interface UserService {

    /**
     * 用户登录，通过微信code换取openid，自动注册新用户，生成token存入Redis
     *
     * @param code 微信小程序登录凭证code
     * @return 包含token和userInfo的Map
     */
    Map<String, Object> login(String code);

    /**
     * 根据用户ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体对象
     */
    User getUserById(Long id);

    /**
     * 更新用户基本信息（昵称、头像、手机号）
     *
     * @param id       用户ID
     * @param nickname 昵称
     * @param avatar   头像URL
     * @param phone    手机号
     */
    void updateUserInfo(Long id, String nickname, String avatar, String phone);

    /**
     * 绑定用户角色
     *
     * @param id   用户ID
     * @param role 角色值
     */
    void bindRole(Long id, Integer role);

    /**
     * 根据微信openid查询用户
     *
     * @param openid 微信openid
     * @return 用户实体对象，不存在则返回null
     */
    User getUserByOpenid(String openid);

    /**
     * 封禁用户，将状态设为0
     *
     * @param id 用户ID
     */
    void banUser(Long id);

    /**
     * 分页查询用户列表
     *
     * @param page 当前页码
     * @param size 每页条数
     * @return 分页结果对象
     */
    IPage<User> listUsers(int page, int size);
}
