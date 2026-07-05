package middleware

import (
	"database/sql"
	"errors"

	"gotest/internal/pkg/errs"
	"gotest/internal/pkg/response"

	"github.com/gin-gonic/gin"
	"gorm.io/gorm"
)

func ErrorHandler() gin.HandlerFunc {
	return func(c *gin.Context) {
		c.Next()

		if len(c.Errors) > 0 {
			err := c.Errors.Last().Err
			handleError(c, err)
			return
		}
	}
}

func handleError(c *gin.Context, err error) {
	var appErr *errs.AppError
	if errors.As(err, &appErr) {
		response.Error(c, appErr)
		return
	}

	if errors.Is(err, gorm.ErrRecordNotFound) {
		response.ErrorWithCode(c, 40400, "资源不存在")
		return
	}

	if errors.Is(err, sql.ErrNoRows) {
		response.ErrorWithCode(c, 40400, "资源不存在")
		return
	}

	response.Error(c, errs.ErrInternal)
}
