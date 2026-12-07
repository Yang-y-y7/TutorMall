import request from '@/utils/request'

/** 用户列表 */
export const pageUsers = (params) => request.get('/admin/users', { params })

/** 启用 / 禁用账号 */
export const toggleUser = (id, enabled) =>
  request.post(`/admin/users/${id}/status`, null, { params: { enabled } })

/** 评价列表（管理端） */
export const pageAdminReviews = (params) => request.get('/admin/reviews', { params })

/** 隐藏 / 恢复评价 */
export const toggleReview = (id, visible) =>
  request.post(`/admin/reviews/${id}/status`, null, { params: { visible } })

/** 老师主页缓存统计 */
export const getCacheStats = () => request.get('/admin/cache/stats')
