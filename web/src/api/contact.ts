import { api } from '@/utils/request'
import type { User, Department } from '@/types'

export function getUserList() {
  return api<User[]>('GET', '/api/user/list')
}

export function addUser(data: any) {
  return api('POST', '/api/user/add', data)
}

export function updateUser(data: any) {
  return api('POST', '/api/user/update', data)
}

export function deleteUser(id: number) {
  return api('POST', '/api/user/delete', { id })
}

export function changePassword(oldPassword: string, newPassword: string) {
  return api('POST', '/api/user/password', { oldPassword, newPassword })
}

export function getDepartmentList() {
  return api<Department[]>('GET', '/api/department/list')
}

export function addDepartment(data: any) {
  return api('POST', '/api/department/add', data)
}

export function updateDepartment(data: any) {
  return api('POST', '/api/department/update', data)
}

export function deleteDepartment(id: number) {
  return api('POST', '/api/department/delete', { id })
}
