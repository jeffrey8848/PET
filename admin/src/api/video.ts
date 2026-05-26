/**
 * 视频管理API
 * 提供视频列表查询和删除视频的接口
 */
import request from './request'

/**
 * 获取视频列表
 * 支持分页查询
 * @param params - 查询参数（page、pageSize等）
 */
export const getVideoList = (params: any) => request.get('/admin/videos', { params })

/**
 * 删除视频
 * 根据视频ID删除指定视频
 * @param id - 视频ID
 */
export const deleteVideo = (id: number) => request.delete(`/admin/videos/${id}`)
