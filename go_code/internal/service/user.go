package service

import (
	"gotest/internal/model"
	"gotest/internal/pkg/errs"
	"gotest/internal/repository"
)

type UserService struct {
	userRepo *repository.UserRepository
}

func NewUserService(userRepo *repository.UserRepository) *UserService {
	return &UserService{userRepo: userRepo}
}

func (s *UserService) GetUser(id uint) (*model.User, error) {
	user, err := s.userRepo.FindByID(id)
	if err != nil {
		return nil, errs.ErrUserNotFound
	}
	return user, nil
}

func (s *UserService) ListUsers() ([]model.User, error) {
	return s.userRepo.ListAll()
}