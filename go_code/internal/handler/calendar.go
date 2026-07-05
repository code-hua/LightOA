package handler

import (
	"gotest/internal/pkg/errs"
	"gotest/internal/pkg/response"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
)

type CalendarHandler struct {
	calendarService *service.CalendarService
}

func NewCalendarHandler(calendarService *service.CalendarService) *CalendarHandler {
	return &CalendarHandler{calendarService: calendarService}
}

func toUint(v interface{}) uint {
	if v == nil {
		return 0
	}
	switch val := v.(type) {
	case uint:
		return val
	case *uint:
		if val != nil {
			return *val
		}
		return 0
	default:
		return 0
	}
}

// ListEvents 日程列表
// @Summary 日程列表
// @Description 获取日程列表
// @Tags 日程
// @Produce json
// @Success 200 {object} response.Response{data=[]model.CalendarEvent}
// @Router /calendar/list [get]
func (h *CalendarHandler) ListEvents(c *gin.Context) {
	userID, _ := c.Get("user_id")
	departmentID, _ := c.Get("department_id")

	events, err := h.calendarService.ListEvents(toUint(userID), toUint(departmentID))
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, events)
}

// CreateEvent 创建日程
// @Summary 创建日程
// @Description 创建新的日程
// @Tags 日程
// @Accept json
// @Produce json
// @Param body body service.CreateCalendarEventRequest true "日程信息"
// @Success 200 {object} response.Response{data=model.CalendarEvent}
// @Router /calendar/create [post]
func (h *CalendarHandler) CreateEvent(c *gin.Context) {
	var req service.CreateCalendarEventRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	userID, _ := c.Get("user_id")
	userName, _ := c.Get("user_name")

	event, err := h.calendarService.CreateEvent(toUint(userID), userName.(string), &req)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, event)
}

// DeleteEvent 删除日程
// @Summary 删除日程
// @Description 删除日程
// @Tags 日程
// @Accept json
// @Produce json
// @Param body body object{id=int} true "日程ID"
// @Success 200 {object} response.Response
// @Router /calendar/delete [post]
func (h *CalendarHandler) DeleteEvent(c *gin.Context) {
	var req struct {
		ID uint `json:"id" binding:"required"`
	}
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	success, err := h.calendarService.DeleteEvent(req.ID)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, success)
}