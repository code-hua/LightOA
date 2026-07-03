import { api } from '@/utils/request'
import type { Notification } from '@/types'

export function getNotificationList() {
  return api<Notification[]>('GET', '/api/notification/list')
}

export function createNotification(data: { title: string; content: string; type: string }) {
  return api<Notification>('POST', '/api/notification/create', data)
}

export function markNotificationRead(id: number) {
  return api('POST', '/api/notification/read', { id })
}
