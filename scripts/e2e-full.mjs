/**
 * 全量接口交互回归（2026-10-18）
 * 覆盖：家长端主链路 + 老师端接单/排课/课程 + 管理端审核/退款/字典/导出
 * 已在前序会话验证过的接口（登录、注册、个人资料、找老师列表、老师审核、用户管理）只做存在性复跑，不重复展开。
 *
 * 运行：node scripts/e2e-full.mjs
 * 前置：后端 8080 已启动，数据库为 sql/schema.sql + sql/data.sql 的演示数据
 */
const BASE = 'http://127.0.0.1:8080'
const results = []
let failures = 0

const pad = (n) => String(n).padStart(2, '0')
const ymd = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
const addDays = (n) => {
  const d = new Date()
  d.setDate(d.getDate() + n)
  return ymd(d)
}

async function call(method, path, { token, body, raw } = {}) {
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  let payload
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }
  const res = await fetch(BASE + path, { method, headers, body: payload })
  if (raw) {
    const buf = await res.arrayBuffer()
    return { http: res.status, ct: res.headers.get('content-type') || '', size: buf.byteLength }
  }
  const json = await res.json().catch(() => ({ code: -1, message: '非 JSON 响应' }))
  return { http: res.status, ...json }
}

function check(name, res, predicate) {
  const ok = typeof predicate === 'function' ? predicate(res) : res.code === 200
  if (!ok) failures++
  results.push({ name, ok, detail: ok ? '' : `code=${res.code} msg=${res.message || ''} http=${res.http}` })
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${ok ? '' : `  ← ${res.code} ${res.message || ''}`}`)
  return res
}

async function login(account, password) {
  const res = await call('POST', '/api/auth/login', { body: { account, password } })
  if (res.code !== 200) throw new Error(`${account} 登录失败: ${res.message}`)
  return res.data.token
}

async function main() {
  console.log('=== 0. 登录 ===')
  const parent = await login('parent01', '123456')
  const teacher = await login('teacher01', '123456')
  const admin = await login('admin', 'admin123')
  console.log('PASS  三个角色登录（parent01 / teacher01 / admin）')

  console.log('\n=== 1. 字典与公开老师 ===')
  const subjects = check('GET /api/dict/subjects', await call('GET', '/api/dict/subjects'), (r) => r.code === 200 && r.data.length > 0)
  const grades = check('GET /api/dict/grades', await call('GET', '/api/dict/grades'), (r) => r.code === 200 && r.data.length > 0)
  const subjectId = subjects.data[0].id
  const gradeId = grades.data[0].id
  check('GET /api/teachers?keyword&sort', await call('GET', `/api/teachers?pageNum=1&pageSize=8&keyword=数学&sort=rating`))
  check('GET /api/teachers/hot', await call('GET', '/api/teachers/hot?limit=5'))
  check('GET /api/teachers/2', await call('GET', '/api/teachers/2'))
  check('GET /api/teachers/2/schedules', await call('GET', '/api/teachers/2/schedules'))

  console.log('\n=== 2. 收藏 ===')
  check('POST /api/parent/favorites/2/toggle', await call('POST', '/api/parent/favorites/2/toggle', { token: parent }), (r) => r.code === 200 && r.data === true)
  check('GET /api/parent/favorites', await call('GET', '/api/parent/favorites?pageNum=1&pageSize=5', { token: parent }))
  await call('POST', '/api/parent/favorites/2/toggle', { token: parent }) // 还原

  console.log('\n=== 3. 学员档案 CRUD ===')
  check('GET /api/parent/students', await call('GET', '/api/parent/students', { token: parent }))
  const created = check('POST /api/parent/students', await call('POST', '/api/parent/students', {
    token: parent,
    body: { studentName: 'E2E测试学员', gender: 1, birthYear: 2012, gradeId, school: '测试小学', learnGoal: '接口回归用，稍后删除' }
  }), (r) => r.code === 200 && r.data)
  const studentId = created.data
  check('GET /api/parent/students/{id}', await call('GET', `/api/parent/students/${studentId}`, { token: parent }))
  check('PUT /api/parent/students/{id}', await call('PUT', `/api/parent/students/${studentId}`, {
    token: parent,
    body: { studentName: 'E2E测试学员改', gender: 1, birthYear: 2012, gradeId, school: '测试小学' }
  }))
  check('PUT /api/parent/students/{id}/default', await call('PUT', `/api/parent/students/${studentId}/default`, { token: parent }))
  // 留在最后删除，先用现有学员下单
  const students = await call('GET', '/api/parent/students', { token: parent })
  const orderStudentId = (students.data.find((s) => s.id !== studentId) || students.data[0]).id

  console.log('\n=== 4. 老师端：资料 / 科目 / 材料 / 上传 ===')
  const profile = check('GET /api/teacher/profile', await call('GET', '/api/teacher/profile', { token: teacher }))
  check('PUT /api/teacher/profile', await call('PUT', '/api/teacher/profile', {
    token: teacher,
    body: {
      realName: profile.data.realName, gender: profile.data.gender, school: profile.data.school,
      major: profile.data.major, enrollYear: profile.data.enrollYear, gradeLevel: profile.data.gradeLevel,
      educationStage: profile.data.educationStage, isNormalMajor: profile.data.isNormalMajor,
      gaokaoProvince: profile.data.gaokaoProvince, gaokaoScore: profile.data.gaokaoScore,
      advantageDesc: profile.data.advantageDesc, teachYears: profile.data.teachYears,
      city: profile.data.city, district: profile.data.district, teachMode: profile.data.teachMode,
      intro: profile.data.intro, teachStyle: profile.data.teachStyle, hourlyPrice: profile.data.hourlyPrice
    }
  }))
  check('GET /api/teacher/subjects', await call('GET', '/api/teacher/subjects', { token: teacher }))
  check('PUT /api/teacher/subjects', await call('PUT', '/api/teacher/subjects', {
    token: teacher,
    body: [{ subjectId, gradeId, price: 120 }]
  }))

  // 上传（1x1 PNG）
  const png = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==', 'base64')
  const form = new FormData()
  form.append('file', new Blob([png], { type: 'image/png' }), 'e2e.png')
  form.append('bizType', 'cert')
  const upRes = await fetch(`${BASE}/api/file/upload`, { method: 'POST', headers: { Authorization: `Bearer ${teacher}` }, body: form })
  const upJson = await upRes.json()
  check('POST /api/file/upload', { http: upRes.status, ...upJson }, (r) => r.code === 200 && r.data?.url)
  const fileUrl = upJson.data?.url

  const cert = check('POST /api/teacher/certifications', await call('POST', '/api/teacher/certifications', {
    token: teacher,
    body: { certType: 1, certName: 'E2E 临时材料', certNo: 'E2E001', fileUrl }
  }), (r) => r.code === 200 && r.data)
  const certDelete = await call('DELETE', `/api/teacher/certifications/${cert.data}`, { token: teacher })
  check('DELETE /api/teacher/certifications/{id}（已通过审核应拒绝）', certDelete, (r) => r.code === 1008)
  console.log(`      预期拒绝：${certDelete.message}（材料由后台清理）`)

  console.log('\n=== 5. 老师端：课程与排课 ===')
  const courses = check('GET /api/teacher/courses', await call('GET', '/api/teacher/courses', { token: teacher }))
  const course = check('POST /api/teacher/courses', await call('POST', '/api/teacher/courses', {
    token: teacher,
    body: { subjectId, gradeId, courseName: 'E2E 测试课程', courseType: 1, duration: 60, price: 100, lessonCount: 1, validDays: 30, description: '接口回归用' }
  }), (r) => r.code === 200 && r.data)
  const courseId = course.data
  check('PUT /api/teacher/courses/{id}', await call('PUT', `/api/teacher/courses/${courseId}`, {
    token: teacher,
    body: { subjectId, gradeId, courseName: 'E2E 测试课程改', courseType: 1, duration: 60, price: 110, lessonCount: 1, validDays: 30 }
  }))
  check('POST /api/teacher/courses/{id}/status (停用)', await call('POST', `/api/teacher/courses/${courseId}/status?online=false`, { token: teacher }))
  check('POST /api/teacher/courses/{id}/status (启用)', await call('POST', `/api/teacher/courses/${courseId}/status?online=true`, { token: teacher }))

  const batch = check('POST /api/teacher/schedules/batch', await call('POST', '/api/teacher/schedules/batch', {
    token: teacher,
    body: {
      courseId, startDate: addDays(1), endDate: addDays(4),
      weekdays: [1, 2, 3, 4, 5, 6, 7],
      slots: [{ startTime: '10:00:00', endTime: '11:00:00', price: 100 }]
    }
  }), (r) => r.code === 200 && r.data)
  console.log(`      批量生成 ${batch.data.created} 个 / 跳过 ${batch.data.skipped} 个`)

  /* 逐个整点尝试，避开历史残留时段造成的重叠冲突 */
  let singleRes = null
  for (let h = 8; h <= 21; h++) {
    const start = `${String(h).padStart(2, '0')}:00:00`
    const end = `${String(h + 1).padStart(2, '0')}:00:00`
    const res = await call('POST', '/api/teacher/schedules', {
      token: teacher,
      body: { courseId, teachDate: addDays(6), startTime: start, endTime: end, price: 100 }
    })
    if (res.code === 200) {
      singleRes = res
      break
    }
  }
  const single = check('POST /api/teacher/schedules', singleRes || { code: -1, message: '所有整点时段均冲突' }, (r) => r.code === 200 && r.data)
  const singleId = single.data
  const month = addDays(1).slice(0, 7)
  check('GET /api/teacher/schedules?month', await call('GET', `/api/teacher/schedules?month=${month}`, { token: teacher }))
  check('POST /api/teacher/schedules/{id}/status (停用)', await call('POST', `/api/teacher/schedules/${singleId}/status?enabled=false`, { token: teacher }))
  check('POST /api/teacher/schedules/{id}/status (启用)', await call('POST', `/api/teacher/schedules/${singleId}/status?enabled=true`, { token: teacher }))

  // 取一个真实可约时段用于下单
  const home = await call('GET', '/api/teachers/1')
  const slots = home.data.schedules.flatMap((d) => d.slots)
  if (slots.length < 4) throw new Error(`可约时段不足（当前 ${slots.length} 个），无法跑完下单链路`)

  console.log('\n=== 6. 家长下单 → 支付 → 老师履约 → 完成 → 评价 ===')
  async function createOrder(slot) {
    const token = await call('GET', '/api/parent/orders/token', { token: parent })
    return call('POST', '/api/parent/orders', {
      token: parent,
      body: {
        token: token.data, studentId: orderStudentId, courseId: slot.courseId,
        scheduleId: slot.id, contactPhone: '13800000001', remark: 'E2E 回归订单'
      }
    })
  }

  const o1 = check('POST /api/parent/orders', await createOrder(slots[0]), (r) => r.code === 200 && r.data)
  const order1 = o1.data
  check('GET /api/parent/orders', await call('GET', '/api/parent/orders?pageNum=1&pageSize=10', { token: parent }))
  check('GET /api/parent/orders/{id}', await call('GET', `/api/parent/orders/${order1}`, { token: parent }))
  const pay1 = check('POST /api/parent/orders/{id}/pay', await call('POST', `/api/parent/orders/${order1}/pay`, { token: parent, body: { payType: 1 } }), (r) => r.code === 200 && r.data)
  check('POST /api/parent/orders/pay/callback', await call('POST', `/api/parent/orders/pay/callback?payNo=${pay1.data.payNo}`, { token: parent }))

  check('GET /api/teacher/orders', await call('GET', '/api/teacher/orders?pageNum=1&pageSize=10', { token: teacher }))
  check('GET /api/teacher/orders/{id}', await call('GET', `/api/teacher/orders/${order1}`, { token: teacher }))
  check('POST /api/teacher/orders/{id}/confirm', await call('POST', `/api/teacher/orders/${order1}/confirm`, { token: teacher }))
  check('POST /api/teacher/orders/{id}/start', await call('POST', `/api/teacher/orders/${order1}/start`, { token: teacher }))
  check('POST /api/teacher/orders/{id}/end', await call('POST', `/api/teacher/orders/${order1}/end`, { token: teacher }))
  check('POST /api/parent/orders/{id}/confirm', await call('POST', `/api/parent/orders/${order1}/confirm`, { token: parent }))
  const detail1 = await call('GET', `/api/parent/orders/${order1}`, { token: parent })
  check('订单 1 已结算为「已完成」', detail1, (r) => r.code === 200 && r.data.status === 50)

  console.log('\n=== 7. 评价闭环 ===')
  const review = check('POST /api/reviews', await call('POST', '/api/reviews', {
    token: parent,
    body: {
      orderId: order1, rating: 5, attitudeScore: 5, qualityScore: 5, punctualityScore: 5,
      content: 'E2E 回归评价：讲解清晰', anonymous: false
    }
  }), (r) => r.code === 200 && r.data)
  check('GET /api/reviews/my', await call('GET', '/api/reviews/my?pageNum=1&pageSize=5', { token: parent }))
  const teacherReviews = check('GET /api/reviews/teacher', await call('GET', '/api/reviews/teacher?pageNum=1&pageSize=5', { token: teacher }))
  check('POST /api/reviews/{id}/reply', await call('POST', `/api/reviews/${review.data}/reply`, { token: teacher, body: { content: '感谢反馈，会继续保持' } }))
  const adminReviews = check('GET /api/admin/reviews', await call('GET', '/api/admin/reviews?pageNum=1&pageSize=20', { token: admin }))
  const myReview = (adminReviews.data.records || []).find((r) => r.id === review.data) || teacherReviews.data.records[0]
  check('POST /api/admin/reviews/{id}/status (隐藏)', await call('POST', `/api/admin/reviews/${myReview.id}/status?visible=false`, { token: admin }))
  check('POST /api/admin/reviews/{id}/status (恢复显示)', await call('POST', `/api/admin/reviews/${myReview.id}/status?visible=true`, { token: admin }))

  console.log('\n=== 8. 取消 / 退款 / 关闭 ===')
  const o2 = check('POST /api/parent/orders (待取消)', await createOrder(slots[1]), (r) => r.code === 200 && r.data)
  check('POST /api/parent/orders/{id}/cancel', await call('POST', `/api/parent/orders/${o2.data}/cancel`, { token: parent, body: { reason: 'E2E：未支付取消' } }))

  const o3 = check('POST /api/parent/orders (退款流程)', await createOrder(slots[2]), (r) => r.code === 200 && r.data)
  const pay3 = await call('POST', `/api/parent/orders/${o3.data}/pay`, { token: parent, body: { payType: 2 } })
  await call('POST', `/api/parent/orders/pay/callback?payNo=${pay3.data.payNo}`, { token: parent })
  check('POST /api/parent/orders/{id}/cancel (已支付→退款)', await call('POST', `/api/parent/orders/${o3.data}/cancel`, { token: parent, body: { reason: 'E2E：时间冲突申请退款' } }))

  const o3Detail = await call('GET', `/api/parent/orders/${o3.data}`, { token: parent })
  const o3No = o3Detail.data.orderNo
  const refunds = check('GET /api/admin/refunds', await call('GET', '/api/admin/refunds?pageNum=1&pageSize=10', { token: admin }))
  const refund = (refunds.data.records || []).find((r) => r.orderNo === o3No)
  if (refund) {
    check('GET /api/admin/refunds/{id}', await call('GET', `/api/admin/refunds/${refund.id}`, { token: admin }))
    check('POST /api/admin/refunds/{id}/audit', await call('POST', `/api/admin/refunds/${refund.id}/audit`, { token: admin, body: { approved: true, remark: 'E2E 审核通过' } }))
  } else {
    check('退款单已生成', { code: 500, message: '未找到退款单' }, () => false)
  }

  const o4 = check('POST /api/parent/orders (管理员关闭)', await createOrder(slots[3]), (r) => r.code === 200 && r.data)
  check('GET /api/admin/orders', await call('GET', '/api/admin/orders?pageNum=1&pageSize=10', { token: admin }))
  check('GET /api/admin/orders/{id}', await call('GET', `/api/admin/orders/${o4.data}`, { token: admin }))
  check('POST /api/admin/orders/{id}/close', await call('POST', `/api/admin/orders/${o4.data}/close?reason=E2E关闭`, { token: admin }))
  check('GET /api/admin/orders/export', await call('GET', '/api/admin/orders/export', { token: admin, raw: true }), (r) => r.http === 200 && r.size > 0)
  check('GET /api/admin/refunds/export', await call('GET', '/api/admin/refunds/export', { token: admin, raw: true }), (r) => r.http === 200 && r.size > 0)

  console.log('\n=== 9. 消息与资料 ===')
  const messages = check('GET /api/messages', await call('GET', '/api/messages?pageNum=1&pageSize=5', { token: parent }))
  check('GET /api/messages/unread-count', await call('GET', '/api/messages/unread-count', { token: parent }))
  if (messages.data.records?.length) {
    check('POST /api/messages/{id}/read', await call('POST', `/api/messages/${messages.data.records[0].id}/read`, { token: parent }))
  } else {
    console.log('SKIP  POST /api/messages/{id}/read（当前没有消息）')
  }
  check('POST /api/messages/read-all', await call('POST', '/api/messages/read-all', { token: parent }))
  check('GET /api/user/profile', await call('GET', '/api/user/profile', { token: parent }))
  check('PUT /api/user/profile', await call('PUT', '/api/user/profile', { token: parent, body: { nickname: '王女士' } }))

  console.log('\n=== 10. 合规校验 + 新老师完整入驻闭环 ===')
  const repeatSubmit = await call('POST', '/api/teacher/profile/submit', { token: teacher })
  check('POST /api/teacher/profile/submit（已通过应拒绝）', repeatSubmit, (r) => r.code === 3010)

  // 注册一个新老师账号，走「填资料 → 科目 → 材料 → 提交 → 管理员审核通过」
  const newTeacherName = 'e2e_t' + String(Date.now()).slice(-6)
  const reg = await call('POST', '/api/auth/register', {
    body: { username: newTeacherName, password: '123456', confirmPassword: '123456', userType: 2 }
  })
  check('POST /api/auth/register（老师身份）', reg, (r) => r.code === 200)
  const nt = reg.data.token
  check('PUT /api/teacher/profile（新老师）', await call('PUT', '/api/teacher/profile', {
    token: nt,
    body: {
      realName: 'E2E新老师', gender: 1, school: 'E2E大学', major: '数学', enrollYear: 2023,
      gradeLevel: 3, educationStage: 1, isNormalMajor: false, teachYears: 1,
      city: '上海', district: '徐汇区', teachMode: 3, intro: 'E2E 入驻闭环测试', hourlyPrice: 100
    }
  }))
  check('PUT /api/teacher/subjects（新老师）', await call('PUT', '/api/teacher/subjects', {
    token: nt, body: [{ subjectId, gradeId, price: 100 }]
  }))
  check('POST /api/teacher/certifications（新老师）', await call('POST', '/api/teacher/certifications', {
    token: nt, body: { certType: 1, certName: 'E2E 学生证', fileUrl }
  }))
  check('POST /api/teacher/profile/submit（新老师）', await call('POST', '/api/teacher/profile/submit', { token: nt }))
  const pending = check('GET /api/admin/teacher/audits（应出现新老师）', await call('GET', '/api/admin/teacher/audits?auditStatus=0&pageNum=1&pageSize=50', { token: admin }),
    (r) => r.code === 200 && (r.data.records || []).some((x) => x.realName === 'E2E新老师'))
  const newTeacherId = (pending.data.records || []).find((x) => x.realName === 'E2E新老师')?.id
  check('POST /api/admin/teacher/{id}/audit（通过新老师）', await call('POST', `/api/admin/teacher/${newTeacherId}/audit`, {
    token: admin, body: { approved: true, remark: 'E2E 入驻闭环审核通过' }
  }))
  check('POST /api/admin/teacher/{id}/status（上架后下架）', await call('POST', `/api/admin/teacher/${newTeacherId}/status?online=false`, { token: admin }))

  console.log('\n=== 11. 管理端：看板 / 用户 / 字典 / 日志 / 缓存 ===')
  check('GET /api/admin/dashboard/overview', await call('GET', '/api/admin/dashboard/overview', { token: admin }))
  check('GET /api/admin/dashboard/charts', await call('GET', '/api/admin/dashboard/charts?days=30', { token: admin }))
  check('GET /api/admin/users', await call('GET', '/api/admin/users?pageNum=1&pageSize=10', { token: admin }))
  check('POST /api/admin/users/{id}/status (禁用)', await call('POST', `/api/admin/users/${studentId ? 2 : 2}/status?enabled=false`, { token: admin }))
  check('POST /api/admin/users/{id}/status (启用)', await call('POST', `/api/admin/users/2/status?enabled=true`, { token: admin }))
  check('GET /api/admin/logs', await call('GET', '/api/admin/logs?pageNum=1&pageSize=10', { token: admin }))
  check('GET /api/admin/cache/stats', await call('GET', '/api/admin/cache/stats', { token: admin }))

  const dictSubject = check('POST /api/admin/dict/subjects', await call('POST', '/api/admin/dict/subjects', {
    token: admin, body: { subjectName: 'E2E科目', subjectCode: 'e2e_sub', sort: 99, status: 1 }
  }), (r) => r.code === 200 && r.data)
  check('PUT /api/admin/dict/subjects/{id}', await call('PUT', `/api/admin/dict/subjects/${dictSubject.data}`, {
    token: admin, body: { subjectName: 'E2E科目改', subjectCode: 'e2e_sub', sort: 99, status: 1 }
  }))
  check('DELETE /api/admin/dict/subjects/{id}', await call('DELETE', `/api/admin/dict/subjects/${dictSubject.data}`, { token: admin }))

  const dictGrade = check('POST /api/admin/dict/grades', await call('POST', '/api/admin/dict/grades', {
    token: admin, body: { gradeName: 'E2E年级', gradeCode: 'e2e_gra', stage: 1, sort: 99, status: 1 }
  }), (r) => r.code === 200 && r.data)
  check('PUT /api/admin/dict/grades/{id}', await call('PUT', `/api/admin/dict/grades/${dictGrade.data}`, {
    token: admin, body: { gradeName: 'E2E年级改', gradeCode: 'e2e_gra', stage: 1, sort: 99, status: 1 }
  }))
  check('DELETE /api/admin/dict/grades/{id}', await call('DELETE', `/api/admin/dict/grades/${dictGrade.data}`, { token: admin }))
  check('GET /api/admin/dict/subjects', await call('GET', '/api/admin/dict/subjects?pageNum=1&pageSize=10', { token: admin }))
  check('GET /api/admin/dict/grades', await call('GET', '/api/admin/dict/grades?pageNum=1&pageSize=10', { token: admin }))

  console.log('\n=== 12. 清理临时数据并复核关键状态 ===')
  check('DELETE /api/parent/students/{id} (临时学员)', await call('DELETE', `/api/parent/students/${studentId}`, { token: parent }))
  check('DELETE /api/teacher/schedules/{id} (临时时段)', await call('DELETE', `/api/teacher/schedules/${singleId}`, { token: teacher }))
  const after = await call('GET', '/api/teachers?pageNum=1&pageSize=10')
  check('找老师列表恢复 2 位老师', after, (r) => r.code === 200 && r.data.total === 2)

  console.log('\n================ 汇总 ================')
  const passed = results.filter((r) => r.ok).length
  console.log(`用例 ${results.length} 个，通过 ${passed} 个，失败 ${failures} 个`)
  if (failures) {
    console.log('\n失败明细：')
    results.filter((r) => !r.ok).forEach((r) => console.log(` - ${r.name}  ${r.detail}`))
  }
  process.exit(failures ? 1 : 0)
}

main().catch((e) => {
  console.error('脚本异常：', e.message)
  process.exit(2)
})
