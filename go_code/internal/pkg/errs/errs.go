package errs

import (
	"errors"
	"fmt"

	"github.com/go-playground/validator/v10"
)

type AppError struct {
	Code int    `json:"code"`
	Msg  string `json:"msg"`
	Err  error  `json:"-"`
}

func (e *AppError) Error() string {
	if e.Err != nil {
		return fmt.Sprintf("code=%d, msg=%s, err=%v", e.Code, e.Msg, e.Err)
	}
	return fmt.Sprintf("code=%d, msg=%s", e.Code, e.Msg)
}

func (e *AppError) Unwrap() error {
	return e.Err
}

func New(code int, msg string, err error) *AppError {
	return &AppError{Code: code, Msg: msg, Err: err}
}

func Wrap(err error, code int, msg string) *AppError {
	return &AppError{Code: code, Msg: msg, Err: err}
}

var (
	ErrSuccess      = errors.New("success")
	ErrBadRequest   = errors.New("bad request")
	ErrUnauthorized = errors.New("unauthorized")
	ErrForbidden    = errors.New("forbidden")
	ErrNotFound     = errors.New("not found")
	ErrInternal     = errors.New("internal server error")

	ErrUserExists    = errors.New("user already exists")
	ErrUserNotFound  = errors.New("user not found")
	ErrPasswordWrong = errors.New("password wrong")
	ErrTokenInvalid  = errors.New("token invalid")
	ErrTokenExpired  = errors.New("token expired")

	ErrRoleExists   = errors.New("role already exists")
	ErrRoleNotFound = errors.New("role not found")

	ErrFileTooLarge = errors.New("file too large")
	ErrFileInvalid  = errors.New("invalid file type")

	ErrDBOperation  = errors.New("database operation failed")
	ErrParamInvalid = errors.New("invalid parameter")
)

var errCodeMap = map[error]int{
	ErrSuccess:      200,
	ErrBadRequest:   40000,
	ErrUnauthorized: 401,
	ErrForbidden:    403,
	ErrNotFound:     404,
	ErrInternal:     50000,

	ErrUserExists:     10001,
	ErrUserNotFound:   10002,
	ErrPasswordWrong:  10003,
	ErrTokenInvalid:   401,
	ErrTokenExpired:   401,

	ErrRoleExists:   10010,
	ErrRoleNotFound: 10011,

	ErrFileTooLarge: 10020,
	ErrFileInvalid:  10021,

	ErrDBOperation:  50001,
	ErrParamInvalid: 40001,
}

var errMsgMap = map[error]string{
	ErrSuccess:      "success",
	ErrBadRequest:   "请求参数错误",
	ErrUnauthorized: "未授权",
	ErrForbidden:    "权限不足",
	ErrNotFound:     "资源不存在",
	ErrInternal:     "服务器内部错误",

	ErrUserExists:     "用户已存在",
	ErrUserNotFound:   "用户不存在",
	ErrPasswordWrong:  "密码错误",
	ErrTokenInvalid:   "Token无效",
	ErrTokenExpired:   "Token已过期",

	ErrRoleExists:   "角色已存在",
	ErrRoleNotFound: "角色不存在",

	ErrFileTooLarge: "文件过大",
	ErrFileInvalid:  "文件类型无效",

	ErrDBOperation:  "数据库操作失败",
	ErrParamInvalid: "参数无效",
}

func GetCode(err error) int {
	if err == nil {
		return 0
	}

	var appErr *AppError
	if errors.As(err, &appErr) {
		return appErr.Code
	}

	var validationErrors validator.ValidationErrors
	if errors.As(err, &validationErrors) {
		return 40001
	}

	for k, v := range errCodeMap {
		if errors.Is(err, k) {
			return v
		}
	}
	return 50000
}

func GetMsg(err error) string {
	if err == nil {
		return "success"
	}

	var appErr *AppError
	if errors.As(err, &appErr) {
		return appErr.Msg
	}

	var validationErrors validator.ValidationErrors
	if errors.As(err, &validationErrors) {
		return "参数校验失败"
	}

	for k, v := range errMsgMap {
		if errors.Is(err, k) {
			return v
		}
	}
	return "未知错误"
}
