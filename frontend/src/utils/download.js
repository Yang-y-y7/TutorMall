/**
 * 触发浏览器下载：优先使用后端返回的文件名
 */
export function downloadBlob(response, fallbackName = 'export.xlsx') {
  const blob = new Blob([response.data], {
    type: response.headers['content-type'] || 'application/octet-stream'
  })

  let fileName = fallbackName
  const disposition = response.headers['content-disposition'] || ''
  const match = disposition.match(/filename\*=UTF-8''([^;]+)/)
  if (match) {
    try {
      fileName = decodeURIComponent(match[1])
    } catch (e) {
      fileName = fallbackName
    }
  }

  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}
