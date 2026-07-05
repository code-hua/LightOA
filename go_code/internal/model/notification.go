package model

import "time"

type Notification struct {
	ID            uint      `gorm:"primaryKey" json:"id"`
	Title         string    `gorm:"size:100;not null" json:"title"`
	Content       string    `gorm:"type:text" json:"content"`
	Type          string    `gorm:"size:20" json:"type"`
	PublisherID   uint      `gorm:"index" json:"publisherId"`
	PublisherName string    `gorm:"size:20" json:"publisherName"`
	DepartmentID  *uint     `gorm:"index" json:"departmentId"`
	IsRead        bool      `gorm:"default:false" json:"isRead"`
	CreatedAt     time.Time `json:"createTime"`
}

func (Notification) TableName() string {
	return "oa_notification"
}