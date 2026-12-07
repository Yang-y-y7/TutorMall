import request from '@/utils/request'

/** 我的个人资料（手机号本人可见明文） */
export const getMyProfile = () => request.get('/user/profile')

/** 更新昵称 / 绑定或解绑手机号（phone 传空串表示解绑） */
export const updateMyProfile = (data) => request.put('/user/profile', data)
