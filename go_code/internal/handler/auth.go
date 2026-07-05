package handler

import (
	"gotest/internal/middleware"
	"gotest/internal/pkg/errs"
	"gotest/internal/pkg/response"
	"gotest/internal/service"

	"github.com/gin-gonic/gin"
)

type AuthHandler struct {
	authService *service.AuthService
}

func NewAuthHandler(authService *service.AuthService) *AuthHandler {
	return &AuthHandler{authService: authService}
}

// Login 用户登录
// @Summary 用户登录
// @Description 用户名密码登录获取Token
// @Tags 认证
// @Accept json
// @Produce json
// @Param body body service.LoginRequest true "登录信息"
// @Success 200 {object} response.Response{data=object{token=string,user=object}}
// @Router /auth/login [post]
func (h *AuthHandler) Login(c *gin.Context) {
	var req service.LoginRequest
	if err := c.ShouldBindJSON(&req); err != nil {
		response.Error(c, errs.Wrap(err, 40001, "参数校验失败"))
		return
	}

	user, err := h.authService.Login(&req)
	if err != nil {
		response.Error(c, err)
		return
	}

	token, err := middleware.GenerateToken(user.ID, user.Username, user.Role)
	if err != nil {
		response.Error(c, errs.Wrap(err, 50000, "生成Token失败"))
		return
	}

	response.Success(c, gin.H{
		"token": token,
		"user": gin.H{
			"id":             user.ID,
			"username":       user.Username,
			"name":           user.Name,
			"nickname":       user.Name,
			"email":          user.Email,
			"phone":          user.Phone,
			"avatar":         user.Avatar,
			"departmentId":   user.DepartmentID,
			"departmentName": user.DepartmentName,
			"position":       user.Position,
			"role":           user.Role,
		},
	})
}

// GetUserInfo 获取当前用户信息
// @Summary 获取当前用户信息
// @Description 获取当前登录用户的详细信息
// @Tags 认证
// @Produce json
// @Security BearerAuth
// @Success 200 {object} response.Response{data=model.User}
// @Router /auth/user/info [get]
func (h *AuthHandler) GetUserInfo(c *gin.Context) {
	userID, exists := c.Get("user_id")
	if !exists {
		response.Error(c, errs.ErrUnauthorized)
		return
	}

	user, err := h.authService.GetUserByID(userID.(uint))
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, user)
}

// Logout 退出登录
// @Summary 退出登录
// @Description 退出当前登录
// @Tags 认证
// @Produce json
// @Success 200 {object} response.Response
// @Router /auth/user/logout [post]
func (h *AuthHandler) Logout(c *gin.Context) {
	response.Success(c, nil)
}
