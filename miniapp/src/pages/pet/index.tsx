/**
 * 宠物管理页
 * 展示用户宠物列表，支持添加和删除宠物
 * 点击宠物卡片弹出删除确认框
 */
import { View, Text, Input, Button } from '@tarojs/components'
import Taro from '@tarojs/taro'
import { useState, useEffect } from 'react'
import { getPetList, addPet, deletePet } from '../../services/pet'
import PetCard from '../../components/PetCard'

/**
 * 宠物管理页组件
 * 加载宠物列表，提供添加和删除操作
 */
export default function Pet() {
  const [pets, setPets] = useState<any[]>([]) // 宠物列表
  const [showAdd, setShowAdd] = useState(false) // 是否显示添加表单
  const [form, setForm] = useState({ // 添加宠物表单数据
    name: '', // 宠物名称
    type: 'dog', // 宠物类型，默认狗
    breed: '', // 品种
    age: 0, // 年龄
    weight: 0, // 体重（kg）
    gender: 'male', // 性别，默认公
    note: '' // 备注
  })

  /** 页面加载时获取宠物列表 */
  useEffect(() => {
    loadPets()
  }, [])

  /** 加载宠物列表 */
  const loadPets = async () => {
    try {
      const res: any = await getPetList()
      setPets(res.data?.list || []) // 设置宠物列表
    } catch {}
  }

  /**
   * 添加宠物
   * 校验必填字段后调用接口，成功后刷新列表
   */
  const handleAdd = async () => {
    if (!form.name || !form.breed) {
      Taro.showToast({ title: '请填写完整', icon: 'none' }) // 校验提示
      return
    }
    try {
      await addPet(form) // 调用添加宠物接口
      Taro.showToast({ title: '添加成功', icon: 'success' }) // 成功提示
      setShowAdd(false) // 关闭表单
      setForm({ name: '', type: 'dog', breed: '', age: 0, weight: 0, gender: 'male', note: '' }) // 重置表单
      loadPets() // 刷新列表
    } catch {}
  }

  /**
   * 删除宠物
   * @param id - 宠物ID
   */
  const handleDelete = async (id: string) => {
    try {
      await deletePet(id) // 调用删除宠物接口
      Taro.showToast({ title: '删除成功', icon: 'success' }) // 成功提示
      loadPets() // 刷新列表
    } catch {}
  }

  return (
    <View className='pet'>
      <View className='pet__list'>
        {pets.map((pet) => (
          <PetCard key={pet.id} pet={pet} onClick={(id) => {
            Taro.showModal({ // 点击宠物卡片弹出删除确认
              title: '操作',
              content: '确认删除该宠物？',
              success: (res) => { if (res.confirm) handleDelete(id) } // 确认则执行删除
            })
          }} />
        ))}
      </View>
      <Button className='pet__add-btn' onClick={() => setShowAdd(true)}>添加宠物</Button> {/* 打开添加表单 */}
      {showAdd && ( // 添加宠物表单
        <View className='pet__form'>
          <View className='pet__form-item'>
            <Text>名字</Text>
            <Input placeholder='宠物名字' value={form.name} onInput={(e) => setForm({ ...form, name: e.detail.value })} /> {/* 名字输入 */}
          </View>
          <View className='pet__form-item'>
            <Text>品种</Text>
            <Input placeholder='品种' value={form.breed} onInput={(e) => setForm({ ...form, breed: e.detail.value })} /> {/* 品种输入 */}
          </View>
          <View className='pet__form-item'>
            <Text>年龄</Text>
            <Input type='number' placeholder='年龄' value={String(form.age)} onInput={(e) => setForm({ ...form, age: Number(e.detail.value) })} /> {/* 年龄输入 */}
          </View>
          <View className='pet__form-item'>
            <Text>体重(kg)</Text>
            <Input type='digit' placeholder='体重' value={String(form.weight)} onInput={(e) => setForm({ ...form, weight: Number(e.detail.value) })} /> {/* 体重输入 */}
          </View>
          <View className='pet__form-actions'>
            <Button onClick={handleAdd}>确认添加</Button> {/* 确认添加 */}
            <Button onClick={() => setShowAdd(false)}>取消</Button> {/* 取消添加 */}
          </View>
        </View>
      )}
    </View>
  )
}
