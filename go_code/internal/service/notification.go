package service

import (
	"gotest/internal/model"
	"gotest/internal/repository"
)

type NotificationService struct {
	notifRepo *repository.NotificationRepository
}

func NewNotificationService(notifRepo *repository.NotificationRepository) *NotificationService {
	return &NotificationService{notifRepo: notifRepo}
}

type CreateNotificationRequest struct {
	Title   string `json:"title" binding:"required"`
	Content string `json:"content" binding:"required"`
	Type    string `json:"type" binding:"required"`
}

func (s *NotificationService) ListNotifications(userID uint, departmentID uint) ([]model.Notification, error) {
	return s.notifRepo.List(userID, departmentID)
}

func (s *NotificationService) MarkAsRead(id uint) (bool, error) {
	notification, err := s.notifRepo.FindByID(id)
	if err != nil {
		return false, err
	}

	notification.IsRead = true

	if err := s.notifRepo.Update(notification); err != nil {
		return false, err
	}

	return true, nil
}

func (s *NotificationService) CreateNotification(userID uint, userName string, departmentID uint, req *CreateNotificationRequest) (*model.Notification, error) {
	notification := &model.Notification{
		Title:         req.Title,
		Content:       req.Content,
		Type:          req.Type,
		PublisherID:   userID,
		PublisherName: userName,
		IsRead:        false,
	}

	if req.Type == "department" {
		notification.DepartmentID = &departmentID
	}

	if err := s.notifRepo.Create(notification); err != nil {
		return nil, err
	}

	return notification, nil
}