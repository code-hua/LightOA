import { api } from '@/utils/request'
import type { User } from '@/types'

export function loginApi(username: string, password: string) {
  return api<{ token: string } & User>('POST', '/auth/login', { username, password })
}

export function getUserInfo() {
  return api<User>('GET', '/auth/user/info')
}

export function logoutApi() {
  return api('POST', '/auth/user/logout')
}
