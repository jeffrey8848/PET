package com.petcare.modules.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 宠物看护师实体类，对应数据库sitter表，用于存储看护师的个人信息和服务定价
 */
@Data
@TableName("sitter")
public class Sitter {

    /**
     * 看护师主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的用户ID
     */
    private Long userId;

    /**
     * 看护师真实姓名
     */
    private String realName;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 服务区域
     */
    private String serviceArea;

    /**
     * 服务半径（单位：公里）
     */
    private Integer serviceRadius;

    /**
     * 喂猫服务单价
     */
    private BigDecimal priceFeedCat;

    /**
     * 遛狗服务单价
     */
    private BigDecimal priceWalkDog;

    /**
     * 洗澡服务单价
     */
    private BigDecimal priceBath;

    /**
     * 看护师状态（如待审核、已启用、已禁用等）
     */
    private Integer status;

    /**
     * 创建时间，插入时自动填充
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
