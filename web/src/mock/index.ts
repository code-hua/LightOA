import type { User, Department, ApprovalForm, CalendarEvent, Notification, OperateLog } from '@/types'

const users: User[] = [
  { id: 1, username: 'admin', name: '管理员', email: 'admin@lightoa.com', phone: '13800000001', departmentId: 0, departmentName: '总经办', position: '系统管理员', role: 'admin', avatar: '' },
  { id: 2, username: 'zhangsan', name: '张三', email: 'zhangsan@lightoa.com', phone: '13800000002', departmentId: 1, departmentName: '技术部', position: '技术主管', role: 'manager', avatar: '' },
  { id: 3, username: 'lisi', name: '李四', email: 'lisi@lightoa.com', phone: '13800000003', departmentId: 1, departmentName: '技术部', position: '前端工程师', role: 'employee', avatar: '' },
  { id: 4, username: 'wangwu', name: '王五', email: 'wangwu@lightoa.com', phone: '13800000004', departmentId: 2, departmentName: '市场部', position: '市场专员', role: 'employee', avatar: '' },
  { id: 5, username: 'zhaoliu', name: '赵六', email: 'zhaoliu@lightoa.com', phone: '13800000005', departmentId: 2, departmentName: '市场部', position: '市场经理', role: 'manager', avatar: '' },
  { id: 6, username: 'sunqi', name: '孙七', email: 'sunqi@lightoa.com', phone: '13800000006', departmentId: 3, departmentName: '人事部', position: '人事专员', role: 'employee', avatar: '' },
]

const departments: Department[] = [
  { id: 0, name: '总经办', parentId: null, managerId: 1 },
  { id: 1, name: '技术部', parentId: 0, managerId: 2 },
  { id: 2, name: '市场部', parentId: 0, managerId: 5 },
  { id: 3, name: '人事部', parentId: 0, managerId: null },
]

const approvals: ApprovalForm[] = [
  {
    id: 1, type: 'leave', typeName: '请假', applicantId: 3, applicantName: '李四',
    departmentName: '技术部', status: 'pending', approverId: 2, approverName: '张三',
    approvalComment: '', ccList: [], attachments: [],
    content: { leaveType: '事假', startTime: '2026-07-07', endTime: '2026-07-08', reason: '家中有事' },
    createTime: '2026-07-01 09:00:00', updateTime: '2026-07-01 09:00:00',
  },
  {
    id: 2, type: 'reimbursement', typeName: '报销', applicantId: 4, applicantName: '王五',
    departmentName: '市场部', status: 'approved', approverId: 5, approverName: '赵六',
    approvalComment: '同意报销', ccList: [], attachments: [],
    content: { amount: 1500, category: '差旅费', detail: '出差交通费' },
    createTime: '2026-06-28 14:00:00', updateTime: '2026-06-29 10:00:00',
  },
  {
    id: 3, type: 'travel', typeName: '出差', applicantId: 5, applicantName: '赵六',
    departmentName: '市场部', status: 'rejected', approverId: 1, approverName: '管理员',
    approvalComment: '行程与已有安排冲突，请调整', ccList: [], attachments: [],
    content: { destination: '上海', startTime: '2026-07-10', endTime: '2026-07-12', reason: '客户拜访' },
    createTime: '2026-06-25 11:00:00', updateTime: '2026-06-26 09:00:00',
  },
  {
    id: 4, type: 'leave', typeName: '请假', applicantId: 6, applicantName: '孙七',
    departmentName: '人事部', status: 'pending', approverId: 1, approverName: '管理员',
    approvalComment: '', ccList: [], attachments: [],
    content: { leaveType: '年假', startTime: '2026-07-14', endTime: '2026-07-18', reason: '休假旅游' },
    createTime: '2026-07-02 16:00:00', updateTime: '2026-07-02 16:00:00',
  },
]

const calendarEvents: CalendarEvent[] = [
  { id: 1, title: '技术部周会', startTime: '2026-07-07 10:00', endTime: '2026-07-07 11:00', location: '会议室A', remark: '', creatorId: 2, creatorName: '张三', isPublic: true, departmentId: 1 },
  { id: 2, title: '全公司月会', startTime: '2026-07-14 14:00', endTime: '2026-07-14 16:00', location: '大会议厅', remark: '请准时参加', creatorId: 1, creatorName: '管理员', isPublic: true },
  { id: 3, title: '客户会议', startTime: '2026-07-08 09:00', endTime: '2026-07-08 11:00', location: '线上会议', remark: '准备PPT', creatorId: 5, creatorName: '赵六', isPublic: false },
]

const notifications: Notification[] = [
  { id: 1, title: '关于2026年暑假放假通知', content: '根据国家法定节假日安排，2026年暑假放假时间为7月20日至7月31日...', type: 'system', publisherId: 1, publisherName: '管理员', isRead: false, createTime: '2026-07-01 08:00:00' },
  { id: 2, title: '公司WiFi升级公告', content: '为提升办公网络体验，公司将于本周末进行WiFi设备升级...', type: 'system', publisherId: 1, publisherName: '管理员', isRead: false, createTime: '2026-06-30 10:00:00' },
  { id: 3, title: '技术部新规范发布', content: '技术部代码评审规范已更新，请各成员查阅新版文档...', type: 'department', publisherId: 2, publisherName: '张三', departmentId: 1, isRead: true, createTime: '2026-06-28 15:00:00' },
]

let nextApprovalId = 5
let nextEventId = 4
let nextNotificationId = 4

export const mockDB = { users, departments, approvals, calendarEvents, notifications }

export function login(username: string, _password: string): User | null {
  const user = users.find(u => u.username === username)
  return user ? { ...user } : null
}

export function getApprovals(userId: number, role: string): ApprovalForm[] {
  if (role === 'admin' || role === 'manager') {
    return [...approvals]
  }
  return approvals.filter(a => a.applicantId === userId)
}

export function addApproval(approval: Omit<ApprovalForm, 'id' | 'createTime' | 'updateTime'>): ApprovalForm {
  const now = new Date().toLocaleString('zh-CN')
  const newApproval: ApprovalForm = { ...approval, id: nextApprovalId++, createTime: now, updateTime: now }
  approvals.push(newApproval)
  return newApproval
}

export function approveApproval(id: number, status: 'approved' | 'rejected', comment: string): boolean {
  const approval = approvals.find(a => a.id === id)
  if (!approval) return false
  approval.status = status
  approval.approvalComment = comment
  approval.updateTime = new Date().toLocaleString('zh-CN')
  return true
}

export function getCalendarEvents(userId: number, departmentId: number): CalendarEvent[] {
  return calendarEvents.filter(e => e.isPublic || e.creatorId === userId || e.departmentId === departmentId)
}

export function addCalendarEvent(event: Omit<CalendarEvent, 'id'>): CalendarEvent {
  const newEvent: CalendarEvent = { ...event, id: nextEventId++ }
  calendarEvents.push(newEvent)
  return newEvent
}

export function deleteCalendarEvent(id: number): boolean {
  const idx = calendarEvents.findIndex(e => e.id === id)
  if (idx === -1) return false
  calendarEvents.splice(idx, 1)
  return true
}

export function getNotifications(userId: number, departmentId: number): Notification[] {
  return notifications.filter(n => n.type === 'system' || n.departmentId === departmentId)
}

export function markNotificationRead(id: number): boolean {
  const n = notifications.find(n => n.id === id)
  if (!n) return false
  n.isRead = true
  return true
}

export function addNotification(data: { title: string; content: string; type: string }, user: User): Notification {
  const newNotif: Notification = {
    id: nextNotificationId++,
    title: data.title,
    content: data.content,
    type: data.type as 'system' | 'department',
    publisherId: user.id,
    publisherName: user.name,
    departmentId: data.type === 'department' ? user.departmentId : undefined,
    isRead: false,
    createTime: new Date().toLocaleString('zh-CN'),
  }
  notifications.push(newNotif)
  return newNotif
}
