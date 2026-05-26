package com.petcare.modules.pet.service;

import com.petcare.modules.pet.entity.Pet;

import java.util.List;

/**
 * 宠物业务逻辑接口，定义宠物的增删改查操作
 */
public interface PetService {

    /**
     * 创建宠物
     *
     * @param pet 宠物实体对象
     * @return 创建后的宠物实体（含自增ID）
     */
    Pet createPet(Pet pet);

    /**
     * 根据宠物ID查询宠物信息
     *
     * @param id 宠物ID
     * @return 宠物实体对象
     */
    Pet getPetById(Long id);

    /**
     * 根据用户ID查询其所有宠物列表
     *
     * @param userId 用户ID
     * @return 该用户的宠物列表
     */
    List<Pet> listByUserId(Long userId);

    /**
     * 更新宠物信息
     *
     * @param pet 宠物实体对象（需包含ID）
     * @return 更新后的宠物实体
     */
    Pet updatePet(Pet pet);

    /**
     * 删除宠物，需验证宠物归属用户
     *
     * @param id     宠物ID
     * @param userId 用户ID，用于归属校验
     */
    void deletePet(Long id, Long userId);
}
