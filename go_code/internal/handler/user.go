package handler

import (
	"gotest/internal/pkg/response"
	"gotest/internal/repository"

	"github.com/gin-gonic/gin"
	"gorm.io/gorm"
)

var userRepo *repository.UserRepository

func InitUserHandler(db *gorm.DB) {
	userRepo = repository.NewUserRepository(db)
}

// ListUsers 用户列表（简单版）
// @Summary 用户列表
// @Description 获取所有用户列表
// @Tags 用户
// @Produce json
// @Success 200 {object} response.Response{data=[]model.User}
// @Router /api/user/list [get]
func ListUsers(c *gin.Context) {
	users, err := userRepo.ListAll()
	if err != nil {
		response.Error(c, err)
		return
	}

	response.Success(c, users)
}
