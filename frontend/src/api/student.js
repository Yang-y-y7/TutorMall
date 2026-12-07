import request from '@/utils/request'

/** 我的学员列表 */
export const listStudents = () => request.get('/parent/students')

/** 新增学员 */
export const createStudent = (data) => request.post('/parent/students', data)

/** 编辑学员 */
export const updateStudent = (id, data) => request.put(`/parent/students/${id}`, data)

/** 删除学员 */
export const deleteStudent = (id) => request.delete(`/parent/students/${id}`)

/** 设为默认学员 */
export const setDefaultStudent = (id) => request.put(`/parent/students/${id}/default`)
