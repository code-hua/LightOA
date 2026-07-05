package model

import "time"

type User struct {
	ID             uint      `gorm:"primaryKey" json:"id"`
	Username       string    `gorm:"uniqueIndex;size:20;not null" json:"username"`
	Password       string    `gorm:"size:128;not null" json:"-"`
	Name           string    `gorm:"column:nickname;size:20" json:"name"`
	Email          string    `gorm:"size:50" json:"email"`
	Phone          string    `gorm:"size:20" json:"phone"`
	Avatar         string    `gorm:"size:255" json:"avatar"`
	DepartmentID   *uint     `gorm:"index" json:"departmentId"`
	DepartmentName string    `gorm:"-" json:"departmentName"`
	Position       string    `gorm:"size:50" json:"position"`
	Role           string    `gorm:"size:20;default:employee" json:"role"`
	Status         int       `gorm:"default:1" json:"status"`
	CreatedAt      time.Time `json:"created_at"`
	UpdatedAt      time.Time `json:"updated_at"`
}

func (User) TableName() string {
	return "oa_user"
}
