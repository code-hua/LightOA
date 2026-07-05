package service

import (
	"gotest/internal/model"
	"gotest/internal/repository"
)

type DepartmentService struct {
	deptRepo *repository.DepartmentRepository
}

func NewDepartmentService(deptRepo *repository.DepartmentRepository) *DepartmentService {
	return &DepartmentService{deptRepo: deptRepo}
}

func (s *DepartmentService) ListDepartments() ([]model.Department, error) {
	return s.deptRepo.List()
}