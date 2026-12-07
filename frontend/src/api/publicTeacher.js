import request from '@/utils/request'

/** 老师列表（公开） */
export const searchTeachers = (params) => request.get('/teachers', { params })

/** 老师主页（公开） */
export const getTeacherHome = (id) => request.get(`/teachers/${id}`)

/** 本周热门老师 */
export const listHotTeachers = (limit = 6) => request.get('/teachers/hot', { params: { limit } })
