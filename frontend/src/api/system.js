import request from '@/utils/request'

/** 操作日志列表 */
export const pageLogs = (params) => request.get('/admin/logs', { params })
