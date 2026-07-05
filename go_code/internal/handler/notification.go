package handler

import (
	"gotest/internal/pkg/errs"
	"gotest/internal/pkg/response"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
)

type NotificationHandler struct {
	notifService *service.NotificationService
}

func NewNotificationHandler(notifService *service.NotificationService) *NotificationHandler {
	return &NotificationHandler{notifService: notifService}
}

// ListNotifications 通知列表
// @Summary 通知列表
// @Description 获取通知列表
// @Tags 通知
// @Produce json
// @Success 200 {object} response.Response{data=[]model.Notification}
// @Router /notification/list [get]
func (h *NotificationHandler) ListNotifications(c *gin.Context) {
	userID, _ := c.Get("user_id")
	departmentID, _ := c.Get("department_id")

	notifications, err := h.notifService.ListNotifications(toUint(userID), toUint(departmentID))
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, notifications)
}

// MarkAsRead 标记已读
// @Summary 标记已读
// @Description 标记通知为已读
// @Tags 通知
// @Accept json
// @Produce json
// @Param body body object{id=int} true "通知ID"
// @Success 200 {object} response.Response
// @Router /notification/read [post]
func (h *NotificationHandler) MarkAsRead(c *gin.Context) {
	var req struct {
		ID uint `json:"id" binding:"required"`
	}
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	success, err := h.notifService.MarkAsRead(req.ID)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, success)
}

// CreateNotification 创建通知
// @Summary 创建通知
// @Description 创建新的通知
// @Tags 通知
// @Accept json
// @Produce json
// @Param body body service.CreateNotificationRequest true "通知信息"
// @Success 200 {object} response.Response{data=model.Notification}
// @Router /notification/create [post]
func (h *NotificationHandler) CreateNotification(c *gin.Context) {
	var req service.CreateNotificationRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	userID, _ := c.Get("user_id")
	userName, _ := c.Get("user_name")
	departmentID, _ := c.Get("department_id")

	notification, err := h.notifService.CreateNotification(toUint(userID), userName.(string), toUint(departmentID), &req)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, notification)
}