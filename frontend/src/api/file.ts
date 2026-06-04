import request from '@/utils/request'

/**
 * 上传文件到 OSS
 * @param file   文件对象
 * @param type   业务类型，如 "license"、"avatar"
 * @returns 文件访问 URL
 */
export function uploadFile(file: File, type = 'common'): Promise<string> {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  return request.post<never, string>('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    timeout: 60000
  })
}
