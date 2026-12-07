import request from '@/utils/request'

/**
 * 上传文件，返回 { url, name, size }
 * @param {File} file 文件对象
 * @param {string} bizType 业务类型，如 cert / avatar
 */
export function uploadFile(file, bizType = 'common') {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    params: { bizType }
  })
}
