/**
 * 科目 / 课程一致性验证
 * 场景：老师新建「语文」课程 → 可教科目应自动出现语文 → 保存科目时漏勾语文也不会丢 → 家长按语文能搜到
 */
const BASE = 'http://127.0.0.1:8080'

async function call(method, path, { token, body } = {}) {
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const res = await fetch(BASE + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) })
  return res.json()
}

const subjects = async (token) => (await call('GET', '/api/teacher/subjects', { token })).data.map((s) => `${s.subjectName}/${s.gradeName}`)

async function main() {
  const login = await call('POST', '/api/auth/login', { body: { account: 'teacher01', password: '123456' } })
  const token = login.data.token

  console.log('初始可教科目：', await subjects(token))

  const dict = await call('GET', '/api/dict/subjects')
  const chinese = dict.data.find((s) => s.name === '语文')
  const grades = await call('GET', '/api/dict/grades')
  const g1 = grades.data.find((g) => g.name === '初一') || grades.data[0]

  // 1. 新建语文课程
  const created = await call('POST', '/api/teacher/courses', {
    token,
    body: { subjectId: chinese.id, gradeId: g1.id, courseName: 'E2E语文验证课', courseType: 1, duration: 60, price: 130, lessonCount: 1, validDays: 30 }
  })
  console.log('新建语文课程：', created.code === 200 ? `id=${created.data}` : created.message)
  const courseId = created.data

  const afterCreate = await subjects(token)
  console.log('建课后可教科目：', afterCreate)
  const autoAdded = afterCreate.some((s) => s.startsWith('语文/'))

  // 2. 保存科目时只提交数学，验证课程引用的语文不会被删
  await call('PUT', '/api/teacher/subjects', {
    token,
    body: [{ subjectId: 2, gradeId: 7, price: 120 }]
  })
  const afterSave = await subjects(token)
  console.log('保存科目后：  ', afterSave)
  const kept = afterSave.some((s) => s.startsWith('语文/'))

  // 3. 家长按语文筛选应能搜到该老师
  const search = await call('GET', `/api/teachers?pageNum=1&pageSize=10&subjectId=${chinese.id}`)
  const found = (search.data.records || []).some((t) => t.id === 1)
  console.log(`家长按「语文」筛选：命中 ${search.data.total} 位，含王浩然=${found}`)

  // 4. 清理测试课程
  const del = await call('DELETE', `/api/teacher/courses/${courseId}`, { token })
  console.log('删除测试课程：', del.code === 200 ? 'ok' : del.message)

  const ok = autoAdded && kept && found
  console.log(ok ? '\nRESULT: PASS 课程与可教科目已联动' : '\nRESULT: FAIL')
  process.exit(ok ? 0 : 1)
}

main().catch((e) => {
  console.error('异常：', e.message)
  process.exit(2)
})
