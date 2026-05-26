package com.petcare.modules.pet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petcare.common.exception.BizException;
import com.petcare.modules.pet.entity.Pet;
import com.petcare.modules.pet.mapper.PetMapper;
import com.petcare.modules.pet.service.PetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 宠物业务逻辑实现类，处理宠物的增删改查核心业务
 */
@Service
@RequiredArgsConstructor
public class PetServiceImpl implements PetService {

    /** 宠物数据访问Mapper */
    private final PetMapper petMapper;

    /**
     * 创建宠物
     *
     * @param pet 宠物实体对象
     * @return 创建后的宠物实体（含自增ID）
     */
    @Override
    public Pet createPet(Pet pet) {
        petMapper.insert(pet);
        return pet;
    }

    /**
     * 根据宠物ID查询宠物信息
     *
     * @param id 宠物ID
     * @return 宠物实体对象
     */
    @Override
    public Pet getPetById(Long id) {
        return petMapper.selectById(id);
    }

    /**
     * 根据用户ID查询其所有宠物列表
     *
     * @param userId 用户ID
     * @return 该用户的宠物列表
     */
    @Override
    public List<Pet> listByUserId(Long userId) {
        return petMapper.selectList(new LambdaQueryWrapper<Pet>()
                .eq(Pet::getUserId, userId));
    }

    /**
     * 更新宠物信息
     *
     * @param pet 宠物实体对象（需包含ID）
     * @return 更新后的宠物实体
     */
    @Override
    public Pet updatePet(Pet pet) {
        petMapper.updateById(pet);
        return pet;
    }

    /**
     * 删除宠物，需验证宠物归属用户，不匹配则抛出业务异常
     *
     * @param id     宠物ID
     * @param userId 用户ID，用于归属校验
     */
    @Override
    public void deletePet(Long id, Long userId) {
        Pet pet = petMapper.selectById(id);
        if (pet == null) {
            throw new BizException("pet not found");
        }
        if (!pet.getUserId().equals(userId)) {
            throw new BizException("not owner");
        }
        petMapper.deleteById(id);
    }
}
