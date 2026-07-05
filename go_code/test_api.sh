#!/bin/bash

# API测试脚本
BASE_URL="http://localhost:32001"

echo "=== 测试登录接口 ==="
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}')
echo "登录响应: $LOGIN_RESPONSE"

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "Token: $TOKEN"

echo ""
echo "=== 测试获取用户信息接口 ==="
curl -s -X GET "$BASE_URL/auth/user/info" \
  -H "token: $TOKEN" | python3 -m json.tool

echo ""
echo "=== 测试退出登录接口 ==="
curl -s -X POST "$BASE_URL/auth/user/logout" \
  -H "token: $TOKEN" | python3 -m json.tool

echo ""
echo "=== 测试用户列表接口 ==="
curl -s -X GET "$BASE_URL/api/user/list" | python3 -m json.tool

echo ""
echo "=== 测试部门列表接口 ==="
curl -s -X GET "$BASE_URL/api/department/list" | python3 -m json.tool

echo ""
echo "=== 测试审批列表接口 ==="
curl -s -X GET "$BASE_URL/api/approval/list" \
  -H "token: $TOKEN" | python3 -m json.tool

echo ""
echo "=== 测试创建审批接口 ==="
curl -s -X POST "$BASE_URL/api/approval/create" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{
    "type": "leave",
    "typeName": "请假",
    "content": {
      "leaveType": "事假",
      "startTime": "2026-07-20",
      "endTime": "2026-07-21",
      "reason": "个人原因"
    }
  }' | python3 -m json.tool

echo ""
echo "=== 测试审批操作接口 ==="
curl -s -X POST "$BASE_URL/api/approval/approve" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{
    "id": 1,
    "status": "approved",
    "comment": "同意请假"
  }' | python3 -m json.tool

echo ""
echo "=== 测试日程列表接口 ==="
curl -s -X GET "$BASE_URL/api/calendar/list" \
  -H "token: $TOKEN" | python3 -m json.tool

echo ""
echo "=== 测试创建日程接口 ==="
curl -s -X POST "$BASE_URL/api/calendar/create" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{
    "title": "测试会议",
    "startTime": "2026-07-15 10:00",
    "endTime": "2026-07-15 11:00",
    "location": "会议室B",
    "remark": "测试日程",
    "isPublic": true
  }' | python3 -m json.tool

echo ""
echo "=== 测试删除日程接口 ==="
curl -s -X POST "$BASE_URL/api/calendar/delete" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{"id": 3}' | python3 -m json.tool

echo ""
echo "=== 测试通知列表接口 ==="
curl -s -X GET "$BASE_URL/api/notification/list" \
  -H "token: $TOKEN" | python3 -m json.tool

echo ""
echo "=== 测试标记通知已读接口 ==="
curl -s -X POST "$BASE_URL/api/notification/read" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{"id": 1}' | python3 -m json.tool

echo ""
echo "=== 测试创建通知接口 ==="
curl -s -X POST "$BASE_URL/api/notification/create" \
  -H "Content-Type: application/json" \
  -H "token: $TOKEN" \
  -d '{
    "title": "测试通知",
    "content": "这是一条测试通知",
    "type": "system"
  }' | python3 -m json.tool

echo ""
echo "=== 所有接口测试完成 ==="