import request from '@/utils/request'

/* ---------- 公开字典 ---------- */
export const getSubjects = () => request.get('/dict/subjects')
export const getGrades = () => request.get('/dict/grades')

/* ---------- 管理端 - 科目 ---------- */
export const pageSubjects = (params) => request.get('/admin/dict/subjects', { params })
export const createSubject = (data) => request.post('/admin/dict/subjects', data)
export const updateSubject = (id, data) => request.put(`/admin/dict/subjects/${id}`, data)
export const deleteSubject = (id) => request.delete(`/admin/dict/subjects/${id}`)

/* ---------- 管理端 - 年级 ---------- */
export const pageGrades = (params) => request.get('/admin/dict/grades', { params })
export const createGrade = (data) => request.post('/admin/dict/grades', data)
export const updateGrade = (id, data) => request.put(`/admin/dict/grades/${id}`, data)
export const deleteGrade = (id) => request.delete(`/admin/dict/grades/${id}`)
