package com.petcare.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petcare.modules.user.entity.User;

/**
 * 用户数据访问接口，继承MyBatis-Plus的BaseMapper，提供用户表的CRUD操作
 */
public interface UserMapper extends BaseMapper<User> {
}
