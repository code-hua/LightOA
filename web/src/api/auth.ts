import { api } from '@/utils/request'
import type { User } from '@/types'

export function loginApi(username: string, password: string) {
  return api<{ token: string } & User>('POST', '/auth/login', { username, password })
}

export function loginFaceApi(embedding: number[]) {
  return api<{ user: User; score: number }>('POST', '/auth/login/face', { embedding })
}

export function registerFaceApi(username: string, embedding: number[]) {
  return api('POST', '/api/face/register', { username, embedding })
}

export function getFaceStatusApi(username: string) {
  return api<{ hasFace: boolean }>('GET', '/api/face/status', undefined, { username })
}

export function getUserInfo() {
  return api<User>('GET', '/auth/user/info')
}

export function logoutApi() {
  return api('POST', '/auth/user/logout')
}
