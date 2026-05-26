package com.petcare.modules.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类，对应数据库user表，存储用户基本信息
 */
@Data
@TableName("user")
public class User {

    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 微信小程序openid，用户唯一标识 */
    private String openid;

    /** 微信开放平台unionid，用于多应用联合 */
    private String unionid;

    /** 用户角色，0-普通用户，其他值表示不同角色 */
    private Integer role;

    /** 用户昵称 */
    private String nickname;

    /** 用户头像URL */
    private String avatar;

    /** 用户手机号 */
    private String phone;

    /** 用户状态，1-正常，0-封禁 */
    private Integer status;

    /** 创建时间，插入时自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
