package com.petcare.modules.pet.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petcare.modules.pet.entity.Pet;

/**
 * 宠物数据访问接口，继承MyBatis-Plus的BaseMapper，提供宠物表的CRUD操作
 */
public interface PetMapper extends BaseMapper<Pet> {
}
