import request from '@/utils/request'

/** 管理端核心指标 */
export const getOverview = () => request.get('/admin/dashboard/overview')

/** 管理端图表数据 */
export const getCharts = (days = 30) => request.get('/admin/dashboard/charts', { params: { days } })
