export type UserRole = 'employee' | 'manager' | 'admin'

export interface User {
  id: number
  username: string
  name: string
  avatar?: string
  email: string
  phone: string
  departmentId: number
  departmentName: string
  position: string
  role: UserRole
}

export interface Department {
  id: number
  name: string
  parentId: number | null
  managerId: number | null
  children?: Department[]
}

export type ApprovalType = 'leave' | 'reimbursement' | 'travel' | 'seal'
export type ApprovalStatus = 'pending' | 'approved' | 'rejected'

export interface ApprovalForm {
  id: number
  type: ApprovalType
  typeName: string
  applicantId: number
  applicantName: string
  departmentName: string
  content: Record<string, any>
  attachments: Attachment[]
  status: ApprovalStatus
  approverId: number | null
  approverName: string | null
  approvalComment: string
  ccList: number[]
  createTime: string
  updateTime: string
}

export interface Attachment {
  id: number
  name: string
  url: string
  size: number
  type: string
}

export interface CalendarEvent {
  id: number
  title: string
  startTime: string
  endTime: string
  location: string
  remark: string
  creatorId: number
  creatorName: string
  isPublic: boolean
  departmentId?: number
}

export interface Notification {
  id: number
  title: string
  content: string
  type: 'system' | 'department'
  publisherId: number
  publisherName: string
  departmentId?: number
  isRead: boolean
  createTime: string
}

export interface OperateLog {
  id: number
  userId: number
  username: string
  action: string
  module: string
  detail: string
  ip: string
  createTime: string
}
