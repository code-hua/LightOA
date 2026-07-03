import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { mockRequest } from '@/mock/routes'

const isDev = import.meta.env.DEV
const useMock = import.meta.env.VITE_USE_MOCK === 'true' || isDev

const request = axios.create({
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('sso_token')
  if (token) {
    config.headers['token'] = token
  }
  return config
})

function handle401(msg?: string) {
  localStorage.removeItem('sso_token')
  localStorage.removeItem('sso_user')
  ElMessage.error(msg || '登录已过期，请重新登录')
  router.push('/login')
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 401) {
      handle401(res.msg)
      return Promise.reject(new Error(res.msg))
    }
    if (res.code !== 200) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.response?.status === 401) {
      handle401()
      return Promise.reject(error)
    }
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export function api<T = any>(method: string, url: string, data?: any, params?: any): Promise<{ code: number; data: T; msg: string }> {
  if (useMock) {
    return Promise.resolve(mockRequest(method, url, data, params))
  }
  if (method === 'GET') return request.get(url, { params }) as any
  if (method === 'DELETE') return request.delete(url, { data }) as any
  return request.post(url, data) as any
}

export default request
