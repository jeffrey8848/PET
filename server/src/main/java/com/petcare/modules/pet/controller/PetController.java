package com.petcare.modules.pet.controller;

import com.petcare.common.result.Result;
import com.petcare.modules.pet.entity.Pet;
import com.petcare.modules.pet.service.PetService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 宠物控制器，处理宠物的创建、查询、更新、删除等HTTP请求
 */
@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    /** 宠物业务逻辑服务 */
    private final PetService petService;

    /**
     * 创建宠物，自动从请求中获取当前用户ID并设置到宠物对象
     *
     * @param request HTTP请求，从中获取userId属性
     * @param pet     宠物实体对象
     * @return 创建后的宠物信息Result
     */
    @PostMapping("/create")
    public Result<Pet> createPet(HttpServletRequest request, @RequestBody Pet pet) {
        Long userId = (Long) request.getAttribute("userId");
        pet.setUserId(userId);
        Pet created = petService.createPet(pet);
        return Result.success(created);
    }

    /**
     * 查询当前登录用户的所有宠物列表
     *
     * @param request HTTP请求，从中获取userId属性
     * @return 宠物列表Result
     */
    @GetMapping("/list")
    public Result<List<Pet>> listByUserId(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Pet> list = petService.listByUserId(userId);
        return Result.success(list);
    }

    /**
     * 根据宠物ID查询宠物详情
     *
     * @param id 宠物ID，路径变量
     * @return 宠物信息Result
     */
    @GetMapping("/{id}")
    public Result<Pet> getPetById(@PathVariable Long id) {
        Pet pet = petService.getPetById(id);
        return Result.success(pet);
    }

    /**
     * 更新宠物信息，路径中的ID会覆盖请求体中的ID
     *
     * @param id  宠物ID，路径变量
     * @param pet 宠物实体对象，包含更新字段
     * @return 更新后的宠物信息Result
     */
    @PutMapping("/{id}")
    public Result<Pet> updatePet(@PathVariable Long id, @RequestBody Pet pet) {
        pet.setId(id);
        Pet updated = petService.updatePet(pet);
        return Result.success(updated);
    }

    /**
     * 删除宠物，需验证当前用户是否为宠物所属用户
     *
     * @param request HTTP请求，从中获取userId属性
     * @param id      宠物ID，路径变量
     * @return 操作结果Result
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePet(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        petService.deletePet(id, userId);
        return Result.success();
    }
}
