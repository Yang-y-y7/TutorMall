<template>
  <div class="login-page">
    <!-- 左侧品牌叙事区：编辑风 × 教育手账 -->
    <aside class="brand-side">
      <div class="brand-top">
        <div class="seal u-display">塾</div>
        <div class="brand-words">
          <span class="brand-name u-display">TutorMall 家教预约</span>
          <span class="brand-sub">在校大学生家教撮合平台</span>
        </div>
      </div>

      <div class="brand-story">
        <h1 class="headline u-display">
          找对老师，<br />从一次预约开始。
        </h1>
        <svg class="scribble" viewBox="0 0 220 14" aria-hidden="true">
          <path d="M4 9 C 40 3, 80 12, 120 7 S 190 4, 216 8" fill="none" stroke="#D97706"
                stroke-width="3" stroke-linecap="round" />
        </svg>

        <ul class="feature-list">
          <li v-for="item in features" :key="item.title" class="feature-item">
            <span class="feature-mark" :class="item.tone" aria-hidden="true" />
            <div>
              <p class="feature-title">{{ item.title }}</p>
              <p class="feature-desc">{{ item.desc }}</p>
            </div>
          </li>
        </ul>
      </div>
    </aside>

    <!-- 右侧登录卡 -->
    <main class="form-side">
      <div class="login-panel">
        <span class="u-tape" aria-hidden="true" />

        <h2 class="panel-title u-display">欢迎回来</h2>
        <p class="panel-sub">登录后继续预约、授课或运营你的平台</p>

        <el-tabs v-model="activeTab" class="login-tabs">
          <el-tab-pane label="密码登录" name="password">
            <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" size="large" @submit.prevent>
              <el-form-item prop="account">
                <el-input v-model="pwdForm.account" placeholder="账号或手机号" :prefix-icon="User" clearable />
              </el-form-item>
              <el-form-item prop="password">
                <el-input
                  v-model="pwdForm.password"
                  type="password"
                  show-password
                  placeholder="密码"
                  :prefix-icon="Lock"
                  @keyup.enter="onPasswordLogin"
                />
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="onPasswordLogin">
                登 录
              </el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="验证码登录" name="sms">
            <el-form ref="smsFormRef" :model="smsForm" :rules="smsRules" size="large" @submit.prevent>
              <el-form-item prop="phone">
                <el-input v-model="smsForm.phone" placeholder="手机号" :prefix-icon="Iphone" clearable />
              </el-form-item>
              <el-form-item prop="code">
                <div class="code-row">
                  <el-input v-model="smsForm.code" placeholder="短信验证码" :prefix-icon="Key" />
                  <el-button :disabled="countdown > 0" @click="onSendCode">
                    {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="onSmsLogin">
                登 录 / 注 册
              </el-button>
              <p class="tip u-muted">仅限已绑定手机号的账号；未绑定请先注册账号并在「个人资料」中绑定</p>
            </el-form>
          </el-tab-pane>
          <el-tab-pane label="注册" name="register">
            <el-form ref="regFormRef" :model="regForm" :rules="regRules" size="large" @submit.prevent>
              <el-form-item prop="userType">
                <div class="role-switch">
                  <button v-for="role in roles" :key="role.value" type="button" class="role-btn"
                          :class="{ active: regForm.userType === role.value }"
                          @click="regForm.userType = role.value">
                    {{ role.label }}
                    <span class="role-hint">{{ role.hint }}</span>
                  </button>
                </div>
              </el-form-item>
              <el-form-item prop="username">
                <el-input v-model="regForm.username" placeholder="登录账号（4-20 位字母、数字或下划线）" :prefix-icon="User" />
              </el-form-item>
              <el-row :gutter="12">
                <el-col :span="12">
                  <el-form-item prop="password">
                    <el-input v-model="regForm.password" type="password" show-password placeholder="密码（6-20 位）" :prefix-icon="Lock" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item prop="confirmPassword">
                    <el-input v-model="regForm.confirmPassword" type="password" show-password placeholder="确认密码" :prefix-icon="Lock" />
                  </el-form-item>
                </el-col>
              </el-row>
              <el-button type="primary" size="large" class="submit-btn" :loading="regLoading" @click="onRegister">
                注册并登录
              </el-button>
              <p class="tip u-muted">
                <template v-if="regForm.userType === 2">
                  注册后需填写入驻资料并提交审核，通过后才会出现在「找老师」列表；手机号可在「个人资料」里绑定
                </template>
                <template v-else>
                  注册后即可为孩子挑老师、下单预约，最多维护 5 个学员档案；手机号可在「个人资料」里绑定
                </template>
              </p>
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <el-divider content-position="left" class="demo-divider">
          <span class="u-muted" style="font-size: var(--fs-xs)">演示账号 · 点击自动填入</span>
        </el-divider>
        <div class="demo-accounts">
          <button v-for="acc in demoAccounts" :key="acc.account" type="button" class="demo-chip"
                  @click="fillDemo(acc)">
            <span class="chip-role" :class="acc.tone">{{ acc.role }}</span>
            <span class="chip-account">{{ acc.account }} / {{ acc.password }}</span>
          </button>
        </div>
      </div>

      <p class="form-foot u-muted">TutorMall · 家教预约管理系统</p>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Iphone, Key } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { sendSmsCode, register as registerApi } from '@/api/auth'
import { homePathOf } from '@/router'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('password')
const loading = ref(false)

const pwdFormRef = ref()
const pwdForm = reactive({ account: '', password: '' })
const pwdRules = {
  account: [{ required: true, message: '请输入账号或手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const smsFormRef = ref()
const smsForm = reactive({ phone: '', code: '' })
const smsRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const countdown = ref(0)
let timer = null

/* ---------------- 注册 ---------------- */
const regFormRef = ref()
const regLoading = ref(false)

const regForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  userType: 1
})

const roles = [
  { label: '家长', hint: '给孩子找老师', value: 1 },
  { label: '家教老师', hint: '在校大学生接单', value: 2 }
]

const validateConfirm = (rule, value, callback) => {
  if (value !== regForm.password) {
    callback(new Error('两次输入的密码不一致'))
    return
  }
  callback()
}

const regRules = {
  username: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]{4,20}$/, message: '账号需为 4-20 位字母、数字或下划线', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需在 6-20 位之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
}

const features = [
  { title: '学信认证的大学生家教', desc: '学生证与学信网报告人工核验后上架', tone: 'teal' },
  { title: '按时段预约 · 课后评价', desc: '周历条一眼看未来 7 天空档，一单一评', tone: 'amber' },
  { title: '家长 / 老师 / 管理三端', desc: '各端独立工作台，订单状态实时推送', tone: 'neutral' }
]

const demoAccounts = [
  { role: '管理员', account: 'admin', password: 'admin123', tone: 'ink' },
  { role: '家长', account: 'parent01', password: '123456', tone: 'teal' },
  { role: '老师', account: 'teacher01', password: '123456', tone: 'amber' }
]

/* 点击演示账号：切到密码登录并自动填入 */
function fillDemo(acc) {
  activeTab.value = 'password'
  pwdForm.account = acc.account
  pwdForm.password = acc.password
  ElMessage.success(`已填入${acc.role}演示账号，点击登录即可`)
}

function startCountdown(seconds) {
  countdown.value = seconds
  clearInterval(timer)
  timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
}

async function onSendCode() {
  if (!/^1[3-9]\d{9}$/.test(smsForm.phone)) {
    ElMessage.warning('请先输入正确的手机号')
    return
  }
  const res = await sendSmsCode(smsForm.phone, 'login')
  startCountdown(60)
  if (res.data?.devCode) {
    smsForm.code = res.data.devCode
    ElMessage.success(`开发环境验证码：${res.data.devCode}（已自动填入）`)
  } else {
    ElMessage.success('验证码已发送')
  }
}

function goNext() {
  const redirect = route.query.redirect
  const target = redirect || homePathOf(userStore.userType)
  router.replace(target)
}

/* 注册：成功后后端直接返回登录态，注册即登录 */
async function onRegister() {
  const valid = await regFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  regLoading.value = true
  try {
    /* 账号注册：只需账号 + 密码，手机号在家长端/老师端「个人资料」里绑定 */
    const res = await registerApi({
      username: regForm.username,
      password: regForm.password,
      confirmPassword: regForm.confirmPassword,
      userType: regForm.userType
    })
    userStore.applyLogin(res.data)
    ElMessage.success(regForm.userType === 2 ? '注册成功，请先完成入驻认证' : '注册成功')
    goNext()
  } finally {
    regLoading.value = false
  }
}

async function onPasswordLogin() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await userStore.login({ account: pwdForm.account, password: pwdForm.password })
    ElMessage.success('登录成功')
    goNext()
  } finally {
    loading.value = false
  }
}

async function onSmsLogin() {
  const valid = await smsFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    await userStore.smsLogin({ phone: smsForm.phone, code: smsForm.code })
    ElMessage.success('登录成功')
    goNext()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* ============ 整页：手账纸面 + ruled lines ============ */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: stretch;
  background:
    radial-gradient(720px 420px at 85% -8%, rgba(15, 118, 110, 0.08), transparent 62%),
    radial-gradient(560px 380px at 108% 112%, rgba(217, 119, 6, 0.08), transparent 60%),
    repeating-linear-gradient(
      to bottom,
      transparent 0,
      transparent 31px,
      rgba(28, 25, 23, 0.025) 31px,
      rgba(28, 25, 23, 0.025) 32px
    ),
    var(--paper);
}

/* ============ 左侧品牌叙事区 ============ */
.brand-side {
  flex: 1.15;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  padding: var(--space-12) var(--space-12) var(--space-8);
  position: relative;
}

.brand-top {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

/* 印章式品牌印 */
.seal {
  width: 46px;
  height: 46px;
  border-radius: var(--radius-md);
  background: var(--primary);
  color: var(--surface);
  font-size: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  transform: rotate(-3deg);
  box-shadow: inset 0 0 0 2px rgba(250, 248, 244, 0.35), 0 4px 12px -4px rgba(15, 118, 110, 0.5);
}

.brand-words {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.brand-name {
  font-size: var(--fs-xl);
  font-weight: 600;
  color: var(--ink);
  letter-spacing: 0.02em;
}

.brand-sub {
  font-size: var(--fs-xs);
  color: var(--ink-3);
  letter-spacing: 0.08em;
}

.brand-story {
  margin: auto 0;
  padding: var(--space-8) 0;
  max-width: 460px;
}

.headline {
  margin: 0;
  font-size: 42px;
  line-height: 1.35;
  color: var(--ink);
  letter-spacing: 0.02em;
}

/* 手绘琥珀下划线 */
.scribble {
  display: block;
  width: 216px;
  height: 14px;
  margin-top: var(--space-2);
}

.feature-list {
  list-style: none;
  margin: var(--space-8) 0 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.feature-item {
  display: flex;
  gap: var(--space-3);
  align-items: flex-start;
}

/* 手册列表记号：色块小方章 */
.feature-mark {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  margin-top: 5px;
  flex-shrink: 0;
  transform: rotate(-4deg);
}

.feature-mark.teal {
  background: var(--primary);
}

.feature-mark.amber {
  background: var(--accent);
}

.feature-mark.neutral {
  background: var(--ink-3);
}

.feature-title {
  margin: 0;
  font-size: var(--fs-md);
  font-weight: 500;
  color: var(--ink);
}

.feature-desc {
  margin: 3px 0 0;
  font-size: var(--fs-sm);
  color: var(--ink-3);
}

/* ============ 右侧登录卡 ============ */
.form-side {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-8);
  position: relative;
}

.form-side::before {
  content: '';
  position: absolute;
  left: 0;
  top: 12%;
  bottom: 12%;
  width: 1px;
  background: repeating-linear-gradient(
    to bottom,
    var(--line) 0,
    var(--line) 6px,
    transparent 6px,
    transparent 12px
  );
}

.login-panel {
  position: relative;
  width: 400px;
  max-width: 100%;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: var(--radius-lg);
  padding: var(--space-8) var(--space-8) var(--space-6);
  box-shadow: var(--shadow-hover);
}

.panel-title {
  margin: 0;
  font-size: var(--fs-2xl);
  color: var(--ink);
}

.panel-sub {
  margin: var(--space-2) 0 var(--space-6);
  font-size: var(--fs-sm);
  color: var(--ink-3);
}

.login-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: var(--line);
}

.submit-btn {
  width: 100%;
  margin-top: var(--space-1);
}

.code-row {
  display: flex;
  gap: var(--space-3);
  width: 100%;
}

.tip {
  margin: var(--space-3) 0 0;
  text-align: center;
}

/* 角色切换：家长 / 家教老师 */
.role-switch {
  display: flex;
  gap: var(--space-2);
  width: 100%;
}

.role-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 1px;
  padding: var(--space-2) var(--space-3);
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--surface);
  cursor: pointer;
  font-size: var(--fs-sm);
  color: var(--ink-2);
  text-align: left;
  transition: border-color var(--dur-fast) var(--ease-out-quart),
              background-color var(--dur-fast) var(--ease-out-quart),
              color var(--dur-fast) var(--ease-out-quart);
}

.role-btn:hover {
  border-color: var(--primary-soft);
  background: var(--primary-faint);
}

.role-btn.active {
  border-color: var(--primary);
  background: var(--primary-faint);
  color: var(--primary);
  font-weight: 500;
}

.role-hint {
  font-size: 11px;
  font-weight: 400;
  color: var(--ink-3);
}

.role-btn.active .role-hint {
  color: var(--primary);
  opacity: 0.75;
}

/* 演示账号：印章芯片 */
.demo-divider {
  margin: var(--space-6) 0 var(--space-4);
}

.demo-accounts {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-2);
}

.demo-chip {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2);
  height: 30px;
  padding: 0 var(--space-3) 0 4px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--el-fill-color-lighter);
  cursor: pointer;
  font-size: var(--fs-xs);
  color: var(--ink-2);
  transition: border-color var(--dur-fast) var(--ease-out-quart),
              transform var(--dur-fast) var(--ease-out-quart),
              background-color var(--dur-fast) var(--ease-out-quart);
}

.demo-chip:hover {
  border-color: var(--primary);
  background: var(--primary-faint);
  transform: translateY(-1px);
}

.demo-chip:active {
  transform: translateY(0) scale(0.97);
}

.chip-role {
  height: 22px;
  padding: 0 var(--space-2);
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.05em;
  color: var(--surface);
}

.chip-role.ink {
  background: var(--ink);
}

.chip-role.teal {
  background: var(--primary);
}

.chip-role.amber {
  background: var(--accent);
}

.chip-account {
  font-variant-numeric: tabular-nums;
}

.form-foot {
  margin: var(--space-6) 0 0;
  font-size: var(--fs-xs);
  letter-spacing: 0.08em;
}

/* ============ 响应式 ============ */
@media (max-width: 1023px) {
  .brand-side {
    display: none;
  }

  .form-side::before {
    display: none;
  }
}
</style>
