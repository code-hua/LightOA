import { api } from '@/utils/request'
import type { ApprovalForm } from '@/types'

export function getApprovalList(mode?: 'apply' | 'approve') {
  return api<ApprovalForm[]>('GET', '/api/approval/list', undefined, mode ? { mode } : undefined)
}

export function createApproval(data: any) {
  return api<ApprovalForm>('POST', '/api/approval/create', data)
}

export function approveApproval(id: number, status: 'approved' | 'rejected', comment: string) {
  return api('POST', '/api/approval/approve', { id, status, comment })
}
