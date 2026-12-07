import request from '@/utils/request'

/** 发送短信验证码，scene：register / login */
export const sendSmsCode = (phone, scene = 'login') =>
  request.post('/auth/sms-code', null, { params: { phone, scene } })

/** 账号密码登录 */
export const login = (data) => request.post('/auth/login', data)

/** 短信验证码登录 */
export const smsLogin = (data) => request.post('/auth/login/sms', data)

/** 注册 */
export const register = (data) => request.post('/auth/register', data)

/** 当前登录用户 */
export const getMe = () => request.get('/auth/me')

/** 退出登录 */
export const logout = () => request.post('/auth/logout')
