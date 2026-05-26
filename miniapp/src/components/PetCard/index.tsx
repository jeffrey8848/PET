/**
 * 宠物卡片组件
 * 展示宠物摘要信息：照片、名称、品种、年龄、体重等
 * 点击时触发回调并传递宠物ID
 */
import { View, Text, Image } from '@tarojs/components'

/** PetCard组件属性接口 */
interface PetCardProps {
  pet: { // 宠物摘要数据
    id: string // 宠物ID
    name: string // 宠物名称
    type: string // 宠物类型（猫/狗等）
    breed: string // 品种
    age: number // 年龄
    weight: number // 体重（kg）
    photo?: string // 照片URL（可选）
  }
  onClick?: (id: string) => void // 点击回调，参数为宠物ID
}

/**
 * 宠物卡片组件
 * 渲染宠物照片和信息，点击触发回调
 * @param props - 组件属性
 * @param props.pet - 宠物数据
 * @param props.onClick - 点击回调
 */
function PetCard({ pet, onClick }: PetCardProps) {
  return (
    <View className='pet-card' onClick={() => onClick?.(pet.id)}>
      <Image className='pet-card__photo' src={pet.photo || ''} mode='aspectFill' /> {/* 宠物照片，aspectFill裁剪模式 */}
      <View className='pet-card__info'>
        <Text className='pet-card__name'>{pet.name}</Text> {/* 宠物名称 */}
        <Text className='pet-card__breed'>{pet.breed}</Text> {/* 品种 */}
        <Text className='pet-card__detail'>{pet.age}岁 · {pet.weight}kg</Text> {/* 年龄和体重 */}
      </View>
    </View>
  )
}

export default PetCard
