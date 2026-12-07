/**
 * 订单状态全局色语（三端只此一套）
 * 与后端 OrderStatusEnum 对齐：10 待支付 → 20 已支付 → 25 老师已确认 → 30 上课中
 * → 40 待家长确认 → 50 已完成；60 已取消 / 70 已关闭 / 80 老师已拒单 / 90 退款中 / 100 已退款
 * 配色见 docs/ui-design.md v2 3.2 节
 */

// 色系：pending（琥珀）/ active（青碧）/ done（绿）/ neutral（暖灰）/ danger（红字）
export const ORDER_STATUS_META = {
  10:  { desc: '待支付',     tone: 'pending' },
  20:  { desc: '已支付待上课', tone: 'active' },
  25:  { desc: '老师已确认',   tone: 'active' },
  30:  { desc: '上课中',       tone: 'active' },
  40:  { desc: '待家长确认',   tone: 'pending' },
  50:  { desc: '已完成',       tone: 'done' },
  60:  { desc: '已取消',       tone: 'neutral' },
  70:  { desc: '已关闭',       tone: 'neutral' },
  80:  { desc: '老师已拒单',   tone: 'neutral' },
  90:  { desc: '退款中',       tone: 'danger' },
  100: { desc: '已退款',       tone: 'neutral' }
}

export function orderStatusDesc(code) {
  return ORDER_STATUS_META[code]?.desc || ''
}

export function orderStatusTone(code) {
  return ORDER_STATUS_META[code]?.tone || 'neutral'
}
