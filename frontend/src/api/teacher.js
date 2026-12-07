import request from '@/utils/request'

/* ---------------- 老师端 ---------------- */

/** 我的入驻资料，未创建时返回 null */
export const getMyProfile = () => request.get('/teacher/profile')

/** 保存入驻资料 */
export const saveMyProfile = (data) => request.put('/teacher/profile', data)

/** 提交审核 */
export const submitAudit = () => request.post('/teacher/profile/submit')

/** 我的可教科目与定价 */
export const getMySubjects = () => request.get('/teacher/subjects')

/** 全量保存可教科目与定价 */
export const saveMySubjects = (list) => request.put('/teacher/subjects', list)

/** 新增认证材料 */
export const addCertification = (data) => request.post('/teacher/certifications', data)

/** 删除认证材料 */
export const removeCertification = (id) => request.delete(`/teacher/certifications/${id}`)

/* ---------------- 管理端 ---------------- */

/** 审核列表 */
export const pageTeacherAudits = (params) => request.get('/admin/teacher/audits', { params })

/** 老师入驻详情 */
export const getTeacherDetail = (id) => request.get(`/admin/teacher/${id}`)

/** 审核老师 */
export const auditTeacher = (id, data) => request.post(`/admin/teacher/${id}/audit`, data)

/** 上架 / 下架 */
export const toggleTeacherStatus = (id, online) =>
  request.post(`/admin/teacher/${id}/status`, null, { params: { online } })
