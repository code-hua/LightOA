package com.stack.api.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stack.api.entity.Approval;
import com.stack.api.mapper.ApprovalMapper;
import com.stack.api.service.IApprovalService;
import org.springframework.stereotype.Service;

@Service
public class ApprovalServiceImpl extends ServiceImpl<ApprovalMapper, Approval> implements IApprovalService {
}
