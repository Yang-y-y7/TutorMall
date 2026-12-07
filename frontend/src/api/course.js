import request from '@/utils/request'

/* ---------------- 老师端 课程 ---------------- */
export const listMyCourses = () => request.get('/teacher/courses')
export const createCourse = (data) => request.post('/teacher/courses', data)
export const updateCourse = (id, data) => request.put(`/teacher/courses/${id}`, data)
export const deleteCourse = (id) => request.delete(`/teacher/courses/${id}`)
export const toggleCourse = (id, online) =>
  request.post(`/teacher/courses/${id}/status`, null, { params: { online } })

/* ---------------- 老师端 排课 ---------------- */
export const batchCreateSchedules = (data) => request.post('/teacher/schedules/batch', data)
export const getMonthSchedules = (month) => request.get('/teacher/schedules', { params: { month } })
export const deleteSchedule = (id) => request.delete(`/teacher/schedules/${id}`)
export const toggleSchedule = (id, enabled) =>
  request.post(`/teacher/schedules/${id}/status`, null, { params: { enabled } })
