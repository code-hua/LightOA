package model

import (
	"database/sql/driver"
	"fmt"
	"time"
)

type Approval struct {
	ID              uint       `gorm:"primaryKey" json:"id"`
	Type            string     `gorm:"size:20;not null" json:"type"`
	TypeName        string     `gorm:"size:20" json:"typeName"`
	ApplicantID     uint       `gorm:"index" json:"applicantId"`
	ApplicantName   string     `gorm:"size:20" json:"applicantName"`
	DepartmentName  string     `gorm:"size:50" json:"departmentName"`
	Content         JSON       `gorm:"type:text" json:"content"`
	Status          string     `gorm:"size:20;default:pending" json:"status"`
	ApproverID      *uint      `gorm:"index" json:"approverId"`
	ApproverName    *string    `gorm:"size:20" json:"approverName"`
	ApprovalComment string     `gorm:"size:500" json:"approvalComment"`
	CcList          string     `gorm:"size:500" json:"ccList"`
	CreatedAt       time.Time  `json:"createTime"`
	UpdatedAt       time.Time  `json:"updateTime"`
}

func (Approval) TableName() string {
	return "oa_approval"
}

type JSON map[string]interface{}

func (j JSON) Value() (driver.Value, error) {
	return fmt.Sprintf("%v", j), nil
}

func (j *JSON) Scan(value interface{}) error {
	if value == nil {
		*j = JSON{}
		return nil
	}
	switch v := value.(type) {
	case []byte:
		*j = JSON{"raw": string(v)}
	case string:
		*j = JSON{"raw": v}
	default:
		*j = JSON{}
	}
	return nil
}