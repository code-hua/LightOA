package repository

import (
	"gotest/internal/model"

	"gorm.io/gorm"
)

type ApprovalRepository struct {
	db *gorm.DB
}

func NewApprovalRepository(db *gorm.DB) *ApprovalRepository {
	return &ApprovalRepository{db: db}
}

func (r *ApprovalRepository) List(userID uint, role string) ([]model.Approval, error) {
	var approvals []model.Approval
	query := r.db

	if role != "admin" && role != "manager" {
		query = query.Where("applicant_id = ?", userID)
	}

	err := query.Order("created_at desc").Find(&approvals).Error
	return approvals, err
}

func (r *ApprovalRepository) Create(approval *model.Approval) error {
	return r.db.Create(approval).Error
}

func (r *ApprovalRepository) FindByID(id uint) (*model.Approval, error) {
	var approval model.Approval
	err := r.db.First(&approval, id).Error
	return &approval, err
}

func (r *ApprovalRepository) Update(approval *model.Approval) error {
	return r.db.Save(approval).Error
}