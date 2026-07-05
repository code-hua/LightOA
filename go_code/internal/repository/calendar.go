package repository

import (
	"gotest/internal/model"

	"gorm.io/gorm"
)

type CalendarRepository struct {
	db *gorm.DB
}

func NewCalendarRepository(db *gorm.DB) *CalendarRepository {
	return &CalendarRepository{db: db}
}

func (r *CalendarRepository) List(userID uint, departmentID uint) ([]model.CalendarEvent, error) {
	var events []model.CalendarEvent
	err := r.db.Where("is_public = ? OR creator_id = ? OR department_id = ?", true, userID, departmentID).
		Order("start_time asc").Find(&events).Error
	return events, err
}

func (r *CalendarRepository) Create(event *model.CalendarEvent) error {
	return r.db.Create(event).Error
}

func (r *CalendarRepository) Delete(id uint) error {
	return r.db.Delete(&model.CalendarEvent{}, id).Error
}