package com.petcare.modules.pet;

import com.petcare.common.exception.BizException;
import com.petcare.modules.pet.entity.Pet;
import com.petcare.modules.pet.mapper.PetMapper;
import com.petcare.modules.pet.service.impl.PetServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 宠物服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    /** 被测宠物Mapper */
    @Mock
    private PetMapper petMapper;

    /** 被测宠物服务实例 */
    @InjectMocks
    private PetServiceImpl petService;

    /**
     * 测试创建宠物 - 应成功插入并返回带ID的宠物对象
     */
    @Test
    void testCreatePet() {
        Pet pet = new Pet();
        pet.setUserId(1L);
        pet.setPetName("Tom");
        pet.setPetType("cat");
        when(petMapper.insert(any(Pet.class))).thenAnswer(invocation -> {
            Pet p = invocation.getArgument(0);
            p.setId(1L);
            return 1;
        });

        Pet result = petService.createPet(pet);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Tom", result.getPetName());
    }

    /**
     * 测试根据用户ID查询宠物列表 - 应返回该用户的所有宠物
     */
    @Test
    void testListByUserId() {
        Pet pet1 = new Pet();
        pet1.setId(1L);
        pet1.setUserId(1L);
        pet1.setPetName("Tom");
        Pet pet2 = new Pet();
        pet2.setId(2L);
        pet2.setUserId(1L);
        pet2.setPetName("Jerry");

        when(petMapper.selectList(any())).thenReturn(Arrays.asList(pet1, pet2));

        List<Pet> result = petService.listByUserId(1L);

        assertEquals(2, result.size());
        assertEquals("Tom", result.get(0).getPetName());
        assertEquals("Jerry", result.get(1).getPetName());
    }

    /**
     * 测试更新宠物信息 - 应调用mapper更新并返回更新后的宠物对象
     */
    @Test
    void testUpdatePet() {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setPetName("Tommy");
        when(petMapper.updateById(any(Pet.class))).thenReturn(1);

        Pet result = petService.updatePet(pet);

        assertNotNull(result);
        assertEquals("Tommy", result.getPetName());
        verify(petMapper).updateById(pet);
    }

    /**
     * 测试删除宠物（宠物主人操作） - 应成功删除自己的宠物
     */
    @Test
    void testDeletePet() {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setUserId(1L);
        when(petMapper.selectById(1L)).thenReturn(pet);
        when(petMapper.deleteById(1L)).thenReturn(1);

        petService.deletePet(1L, 1L);

        verify(petMapper).deleteById(1L);
    }

    /**
     * 测试删除宠物（非宠物主人操作） - 应抛出业务异常且不执行删除
     */
    @Test
    void testDeletePet_NotOwner() {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setUserId(1L);
        when(petMapper.selectById(1L)).thenReturn(pet);

        assertThrows(BizException.class, () -> petService.deletePet(1L, 2L));
        verify(petMapper, never()).deleteById(any());
    }
}
