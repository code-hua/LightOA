package service

import (
	"fmt"
	"gotest/internal/model"
	"gotest/internal/repository"
	"strings"
)

type ApprovalService struct {
	approvalRepo *repository.ApprovalRepository
}

func NewApprovalService(approvalRepo *repository.ApprovalRepository) *ApprovalService {
	return &ApprovalService{approvalRepo: approvalRepo}
}

type CreateApprovalRequest struct {
	Type     string                 `json:"type" binding:"required"`
	TypeName string                 `json:"typeName"`
	Content  map[string]interface{} `json:"content"`
	CcList   []uint                 `json:"ccList"`
}

type ApproveRequest struct {
	ID      uint   `json:"id" binding:"required"`
	Status  string `json:"status" binding:"required"`
	Comment string `json:"comment"`
}

func (s *ApprovalService) ListApprovals(userID uint, role string) ([]model.Approval, error) {
	return s.approvalRepo.List(userID, role)
}

func (s *ApprovalService) CreateApproval(userID uint, userName string, departmentName string, req *CreateApprovalRequest) (*model.Approval, error) {
	content := model.JSON{}
	for k, v := range req.Content {
		content[k] = v
	}

	ccListStr := ""
	if req.CcList != nil {
		strs := make([]string, len(req.CcList))
		for i, id := range req.CcList {
			strs[i] = fmt.Sprintf("%d", id)
		}
		ccListStr = strings.Join(strs, ",")
	}

	approval := &model.Approval{
		Type:           req.Type,
		TypeName:       req.TypeName,
		ApplicantID:    userID,
		ApplicantName:  userName,
		DepartmentName: departmentName,
		Content:        content,
		Status:         "pending",
		CcList:         ccListStr,
	}

	if err := s.approvalRepo.Create(approval); err != nil {
		return nil, err
	}

	return approval, nil
}

func (s *ApprovalService) ApproveApproval(req *ApproveRequest) (bool, error) {
	approval, err := s.approvalRepo.FindByID(req.ID)
	if err != nil {
		return false, err
	}

	approval.Status = req.Status
	approval.ApprovalComment = req.Comment

	if err := s.approvalRepo.Update(approval); err != nil {
		return false, err
	}

	return true, nil
}