import request from '@/utils/request'

/* ---------------- 收藏 ---------------- */
export const toggleFavorite = (teacherId) => request.post(`/parent/favorites/${teacherId}/toggle`)
export const pageFavorites = (params) => request.get('/parent/favorites', { params })

/* ---------------- 评价 ---------------- */
export const createReview = (data) => request.post('/reviews', data)
export const pageMyReviews = (params) => request.get('/reviews/my', { params })
export const pageTeacherReviews = (params) => request.get('/reviews/teacher', { params })
export const replyReview = (id, content) => request.post(`/reviews/${id}/reply`, { content })

/* ---------------- 站内消息 ---------------- */
export const pageMessages = (params) => request.get('/messages', { params })
export const getUnreadCount = () => request.get('/messages/unread-count')
export const markMessageRead = (id) => request.post(`/messages/${id}/read`)
export const markAllRead = () => request.post('/messages/read-all')
