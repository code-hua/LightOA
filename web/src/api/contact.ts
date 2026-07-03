import { api } from '@/utils/request'
import type { User, Department } from '@/types'

export function getUserList() {
  return api<User[]>('GET', '/api/user/list')
}

export function getDepartmentList() {
  return api<Department[]>('GET', '/api/department/list')
}
