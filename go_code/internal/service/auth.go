package service

import (
	"crypto/md5"
	"fmt"
	"gotest/internal/model"
	"gotest/internal/pkg/errs"
	"gotest/internal/repository"
)

type AuthService struct {
	userRepo *repository.UserRepository
}

func NewAuthService(userRepo *repository.UserRepository) *AuthService {
	return &AuthService{userRepo: userRepo}
}

type LoginRequest struct {
	Username string `json:"username" binding:"required"`
	Password string `json:"password" binding:"required"`
}

func (s *AuthService) Login(req *LoginRequest) (*model.User, error) {
	user, err := s.userRepo.FindByUsername(req.Username)
	if err != nil {
		return nil, errs.ErrUserNotFound
	}

	hash := fmt.Sprintf("%x", md5.Sum([]byte(req.Password)))
	if user.Password != hash {
		return nil, errs.ErrPasswordWrong
	}

	return user, nil
}

func (s *AuthService) GetUserByID(id uint) (*model.User, error) {
	user, err := s.userRepo.FindByID(id)
	if err != nil {
		return nil, errs.ErrUserNotFound
	}
	return user, nil
}
