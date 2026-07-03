import { api } from '@/utils/request'
import type { CalendarEvent } from '@/types'

export function getCalendarList() {
  return api<CalendarEvent[]>('GET', '/api/calendar/list')
}

export function createCalendarEvent(data: any) {
  return api<CalendarEvent>('POST', '/api/calendar/create', data)
}

export function deleteCalendarEvent(id: number) {
  return api('DELETE', '/api/calendar/delete', { id })
}
