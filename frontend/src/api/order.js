import request from '@/utils/request'

/* ---------------- 家长端 ---------------- */

/** 获取下单幂等令牌 */
export const getOrderToken = () => request.get('/parent/orders/token')

/** 创建订单 */
export const createOrder = (data) => request.post('/parent/orders', data)

/** 我的订单 */
export const pageMyOrders = (params) => request.get('/parent/orders', { params })

/** 订单详情 */
export const getMyOrder = (id) => request.get(`/parent/orders/${id}`)

/** 取消订单 */
export const cancelOrder = (id, reason) => request.post(`/parent/orders/${id}/cancel`, { reason })

/** 确认完成 */
export const confirmOrder = (id) => request.post(`/parent/orders/${id}/confirm`)

/** 发起模拟支付 */
export const payOrder = (id, payType) => request.post(`/parent/orders/${id}/pay`, { payType })

/** 模拟支付回调 */
export const payCallback = (payNo) => request.post(`/parent/orders/pay/callback?payNo=${payNo}`)

/* ---------------- 老师端 ---------------- */

export const pageTeacherOrders = (params) => request.get('/teacher/orders', { params })
export const confirmOrderByTeacher = (id) => request.post(`/teacher/orders/${id}/confirm`)
export const rejectOrderByTeacher = (id, reason) => request.post(`/teacher/orders/${id}/reject`, { reason })
export const startService = (id) => request.post(`/teacher/orders/${id}/start`)
export const endService = (id) => request.post(`/teacher/orders/${id}/end`)

/* ---------------- 管理端 ---------------- */

export const pageAdminOrders = (params) => request.get('/admin/orders', { params })
export const getAdminOrder = (id) => request.get(`/admin/orders/${id}`)
export const closeOrder = (id, reason) => request.post(`/admin/orders/${id}/close`, null, { params: { reason } })

export const pageRefunds = (params) => request.get('/admin/refunds', { params })
export const auditRefund = (id, data) => request.post(`/admin/refunds/${id}/audit`, data)

/* ---------------- 导出 ---------------- */

export const exportOrders = (params) =>
  request.get('/admin/orders/export', { params, responseType: 'blob' })

export const exportRefunds = (params) =>
  request.get('/admin/refunds/export', { params, responseType: 'blob' })
