import { mockDB, login, getApprovals, addApproval, approveApproval, getCalendarEvents, addCalendarEvent, deleteCalendarEvent, getNotifications, markNotificationRead, addNotification } from '@/mock'
import type { User, ApprovalForm, CalendarEvent, Notification, UserRole } from '@/types'

let currentUser: User | null = null

function getUser(): User {
  if (currentUser) return currentUser
  const saved = localStorage.getItem('sso_user')
  if (saved) {
    currentUser = JSON.parse(saved)
    return currentUser!
  }
  throw new Error('未登录')
}

function ok<T>(data: T) {
  return { code: 200, data, msg: 'success' }
}

function fail(msg: string) {
  return { code: 500, data: null, msg }
}

const mockRoutes: Record<string, (params: any) => any> = {
  'POST /auth/login': ({ body }) => {
    const user = login(body.username, body.password)
    if (!user) return fail('用户名或密码错误')
    currentUser = user
    return ok({ token: 'mock_token_' + user.id, user })
  },
  'GET /auth/user/info': () => ok(getUser()),
  'POST /auth/user/logout': () => { currentUser = null; return ok(null) },
  'GET /api/user/list': () => ok(mockDB.users),
  'GET /api/department/list': () => ok(mockDB.departments),
  'GET /api/approval/list': ({ query }) => {
    const user = getUser()
    return ok(getApprovals(user.id, user.role))
  },
  'POST /api/approval/create': ({ body }) => {
    const user = getUser()
    const approver = mockDB.users.find(u => u.departmentId === user.departmentId && u.role === 'manager')
    return ok(addApproval({
      ...body,
      applicantId: user.id,
      applicantName: user.name,
      departmentName: user.departmentName,
      approverId: approver?.id || 1,
      approverName: approver?.name || '管理员',
      status: 'pending',
      approvalComment: '',
      ccList: body.ccList || [],
      attachments: body.attachments || [],
    }))
  },
  'POST /api/approval/approve': ({ body }) => ok(approveApproval(body.id, body.status, body.comment || '')),
  'GET /api/calendar/list': ({ query }) => {
    const user = getUser()
    return ok(getCalendarEvents(user.id, user.departmentId))
  },
  'POST /api/calendar/create': ({ body }) => {
    const user = getUser()
    return ok(addCalendarEvent({ ...body, creatorId: user.id, creatorName: user.name }))
  },
  'POST /api/calendar/delete': ({ body }) => ok(deleteCalendarEvent(body.id)),
  'GET /api/notification/list': ({ query }) => {
    const user = getUser()
    return ok(getNotifications(user.id, user.departmentId))
  },
  'POST /api/notification/read': ({ body }) => ok(markNotificationRead(body.id)),
  'POST /api/notification/create': ({ body }) => ok(addNotification(body, getUser())),
}

export function mockRequest(method: string, url: string, data?: any, params?: any): any {
  const key = `${method.toUpperCase()} ${url}`
  const handler = mockRoutes[key]
  if (handler) {
    return handler({ body: data, query: params })
  }
  console.warn(`[Mock] 未匹配: ${key}`)
  return fail(`Mock路由未定义: ${key}`)
}
