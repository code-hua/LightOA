package handler

import (
	"gotest/internal/pkg/errs"
	"gotest/internal/pkg/response"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
)

type ApprovalHandler struct {
	approvalService *service.ApprovalService
}

func NewApprovalHandler(approvalService *service.ApprovalService) *ApprovalHandler {
	return &ApprovalHandler{approvalService: approvalService}
}

// ListApprovals 审批列表
// @Summary 审批列表
// @Description 获取审批列表
// @Tags 审批
// @Produce json
// @Success 200 {object} response.Response{data=[]model.Approval}
// @Router /approval/list [get]
func (h *ApprovalHandler) ListApprovals(c *gin.Context) {
	userID, _ := c.Get("user_id")
	role, _ := c.Get("user_role")

	approvals, err := h.approvalService.ListApprovals(userID.(uint), role.(string))
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, approvals)
}

// CreateApproval 创建审批
// @Summary 创建审批
// @Description 创建新的审批申请
// @Tags 审批
// @Accept json
// @Produce json
// @Param body body service.CreateApprovalRequest true "审批信息"
// @Success 200 {object} response.Response{data=model.Approval}
// @Router /approval/create [post]
func (h *ApprovalHandler) CreateApproval(c *gin.Context) {
	var req service.CreateApprovalRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	userID, _ := c.Get("user_id")
	userName, _ := c.Get("user_name")
	departmentName, _ := c.Get("department_name")

	approval, err := h.approvalService.CreateApproval(userID.(uint), userName.(string), departmentName.(string), &req)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, approval)
}

// ApproveApproval 审批操作
// @Summary 审批操作
// @Description 审批通过或拒绝
// @Tags 审批
// @Accept json
// @Produce json
// @Param body body service.ApproveRequest true "审批信息"
// @Success 200 {object} response.Response
// @Router /approval/approve [post]
func (h *ApprovalHandler) ApproveApproval(c *gin.Context) {
	var req service.ApproveRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	success, err := h.approvalService.ApproveApproval(&req)
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, success)
}