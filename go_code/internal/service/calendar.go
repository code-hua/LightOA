package service

import (
	"gotest/internal/model"
	"gotest/internal/repository"
)

type CalendarService struct {
	calendarRepo *repository.CalendarRepository
}

func NewCalendarService(calendarRepo *repository.CalendarRepository) *CalendarService {
	return &CalendarService{calendarRepo: calendarRepo}
}

type CreateCalendarEventRequest struct {
	Title        string `json:"title" binding:"required"`
	StartTime    string `json:"startTime" binding:"required"`
	EndTime      string `json:"endTime" binding:"required"`
	Location     string `json:"location"`
	Remark       string `json:"remark"`
	IsPublic     bool   `json:"isPublic"`
	DepartmentID *uint  `json:"departmentId"`
}

func (s *CalendarService) ListEvents(userID uint, departmentID uint) ([]model.CalendarEvent, error) {
	return s.calendarRepo.List(userID, departmentID)
}

func (s *CalendarService) CreateEvent(userID uint, userName string, req *CreateCalendarEventRequest) (*model.CalendarEvent, error) {
	event := &model.CalendarEvent{
		Title:        req.Title,
		StartTime:    req.StartTime,
		EndTime:      req.EndTime,
		Location:     req.Location,
		Remark:       req.Remark,
		CreatorID:    userID,
		CreatorName:  userName,
		IsPublic:     req.IsPublic,
		DepartmentID: req.DepartmentID,
	}

	if err := s.calendarRepo.Create(event); err != nil {
		return nil, err
	}

	return event, nil
}

func (s *CalendarService) DeleteEvent(id uint) (bool, error) {
	if err := s.calendarRepo.Delete(id); err != nil {
		return false, err
	}
	return true, nil
}