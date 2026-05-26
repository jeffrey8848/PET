package com.petcare.modules.pet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 宠物实体类，对应数据库pet表，存储宠物基本信息
 */
@Data
@TableName("pet")
public class Pet {

    /** 主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID，关联user表 */
    private Long userId;

    /** 宠物名称 */
    private String petName;

    /** 宠物类型，如猫、狗等 */
    private String petType;

    /** 宠物性别，0-母，1-公 */
    private Integer gender;

    /** 宠物年龄 */
    private Integer age;

    /** 备注信息 */
    private String remark;
}
