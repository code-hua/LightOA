package model

import "time"

type CalendarEvent struct {
	ID           uint      `gorm:"primaryKey" json:"id"`
	Title        string    `gorm:"size:100;not null" json:"title"`
	StartTime    string    `gorm:"size:30" json:"startTime"`
	EndTime      string    `gorm:"size:30" json:"endTime"`
	Location     string    `gorm:"size:100" json:"location"`
	Remark       string    `gorm:"size:500" json:"remark"`
	CreatorID    uint      `gorm:"index" json:"creatorId"`
	CreatorName  string    `gorm:"size:20" json:"creatorName"`
	IsPublic     bool      `gorm:"default:false" json:"isPublic"`
	DepartmentID *uint     `gorm:"index" json:"departmentId"`
	CreatedAt    time.Time `json:"created_at"`
}

func (CalendarEvent) TableName() string {
	return "oa_calendar_event"
}