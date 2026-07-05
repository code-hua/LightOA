package handler

import (
	"gotest/internal/pkg/response"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
)

type DepartmentHandler struct {
	deptService *service.DepartmentService
}

func NewDepartmentHandler(deptService *service.DepartmentService) *DepartmentHandler {
	return &DepartmentHandler{deptService: deptService}
}

// ListDepartments 部门列表
// @Summary 部门列表
// @Description 获取所有部门列表
// @Tags 部门
// @Produce json
// @Success 200 {object} response.Response{data=[]model.Department}
// @Router /department/list [get]
func (h *DepartmentHandler) ListDepartments(c *gin.Context) {
	departments, err := h.deptService.ListDepartments()
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, departments)
}