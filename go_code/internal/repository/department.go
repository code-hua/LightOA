package repository

import (
	"gotest/internal/model"

	"gorm.io/gorm"
)

type DepartmentRepository struct {
	db *gorm.DB
}

func NewDepartmentRepository(db *gorm.DB) *DepartmentRepository {
	return &DepartmentRepository{db: db}
}

func (r *DepartmentRepository) List() ([]model.Department, error) {
	var departments []model.Department
	err := r.db.Find(&departments).Error
	return departments, err
}

func (r *DepartmentRepository) FindByID(id uint) (*model.Department, error) {
	var department model.Department
	err := r.db.First(&department, id).Error
	return &department, err
}