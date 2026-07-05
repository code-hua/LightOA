package repository

import (
	"gotest/internal/model"

	"gorm.io/gorm"
)

type NotificationRepository struct {
	db *gorm.DB
}

func NewNotificationRepository(db *gorm.DB) *NotificationRepository {
	return &NotificationRepository{db: db}
}

func (r *NotificationRepository) List(userID uint, departmentID uint) ([]model.Notification, error) {
	var notifications []model.Notification
	err := r.db.Where("type = ? OR department_id = ?", "system", departmentID).
		Order("created_at desc").Find(&notifications).Error
	return notifications, err
}

func (r *NotificationRepository) FindByID(id uint) (*model.Notification, error) {
	var notification model.Notification
	err := r.db.First(&notification, id).Error
	return &notification, err
}

func (r *NotificationRepository) Update(notification *model.Notification) error {
	return r.db.Save(notification).Error
}

func (r *NotificationRepository) Create(notification *model.Notification) error {
	return r.db.Create(notification).Error
}