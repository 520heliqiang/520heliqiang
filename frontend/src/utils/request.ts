import axios from 'axios'
import type { AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { Message } from '@arco-design/web-vue'
import { getToken, removeToken } from './auth'
import { startLoading, stopLoading } from './loading'
import type { ApiResult } from '@/types'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器：自动携带 Token + 开启全局加载
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    startLoading()
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    stopLoading()
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理业务码和错误 + 关闭全局加载
request.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    stopLoading()
    const { data } = response
    if (data.code === 200) {
      return data.data as never
    }
    if (data.code === 401) {
      Message.error('登录已过期，请重新登录')
      removeToken()
      window.location.href = '/'
      return Promise.reject(new Error(data.message))
    }
    Message.error(data.message || '请求失败')
    const err: any = new Error(data.message)
    err.shown = true   // 拦截器已弹出，组件 catch 勿重复提示
    return Promise.reject(err)
  },
  (error) => {
    stopLoading()
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        Message.error('登录已过期，请重新登录')
        removeToken()
        window.location.href = '/'
      } else if (status === 403) {
        Message.error('无权限访问')
      } else if (status === 500) {
        Message.error('服务器内部错误')
      } else {
        Message.error(error.response.data?.message || '请求失败')
      }
    } else if (error.code === 'ECONNABORTED') {
      Message.error('请求超时，请稍后重试')
    } else {
      Message.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export default request
