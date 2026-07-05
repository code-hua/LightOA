package model

import "time"

type Department struct {
	ID        uint       `gorm:"primaryKey" json:"id"`
	Name      string     `gorm:"size:50;not null" json:"name"`
	ParentID  *uint      `gorm:"index" json:"parentId"`
	ManagerID *uint      `gorm:"index" json:"managerId"`
	CreatedAt time.Time  `json:"created_at"`
	UpdatedAt time.Time  `json:"updated_at"`
}

func (Department) TableName() string {
	return "oa_department"
}