package response

import (
	"net/http"

	"gotest/internal/pkg/errs"

	"github.com/gin-gonic/gin"
)

type Response struct {
	Code int    `json:"code"`
	Msg  string `json:"msg"`
	Data any    `json:"data"`
}

func Success(c *gin.Context, data any) {
	c.JSON(http.StatusOK, Response{
		Code: 200,
		Msg:  "success",
		Data: data,
	})
}

func Error(c *gin.Context, err error) {
	c.JSON(http.StatusOK, Response{
		Code: errs.GetCode(err),
		Msg:  errs.GetMsg(err),
		Data: nil,
	})
}

func ErrorWithMsg(c *gin.Context, err error, msg string) {
	c.JSON(http.StatusOK, Response{
		Code: errs.GetCode(err),
		Msg:  msg,
		Data: nil,
	})
}

func ErrorWithCode(c *gin.Context, code int, msg string) {
	c.JSON(http.StatusOK, Response{
		Code: code,
		Msg:  msg,
		Data: nil,
	})
}

func Page(c *gin.Context, list any, total int64) {
	c.JSON(http.StatusOK, Response{
		Code: 200,
		Msg:  "success",
		Data: gin.H{
			"list":  list,
			"total": total,
		},
	})
}
