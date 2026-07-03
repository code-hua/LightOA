package com.stack.api.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.stack.api.entity.Approval;
import com.stack.api.entity.Department;
import com.stack.api.entity.User;
import com.stack.api.pojo.ApprovalApproveVo;
import com.stack.api.pojo.ApprovalCreateVo;
import com.stack.api.pojo.Result;
import com.stack.api.service.IApprovalService;
import com.stack.api.service.IDepartmentService;
import com.stack.api.service.IUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "审批管理")
@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    @Autowired
    private IApprovalService approvalService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IDepartmentService departmentService;

    @ApiOperation("审批列表")
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String mode) {
        int userId = StpUtil.getLoginIdAsInt();

        QueryWrapper<Approval> wrapper = new QueryWrapper<>();
        if ("approve".equals(mode)) {
            // 我的审批：只看我是审批人的
            wrapper.eq("approver_id", userId);
        } else if ("apply".equals(mode)) {
            // 我的申请：只看我是申请人的
            wrapper.eq("applicant_id", userId);
        }
        // mode为空时返回全部（管理员用）
        wrapper.orderByDesc("create_time");
        List<Approval> approvals = approvalService.list(wrapper);

        List<Map<String, Object>> result = new ArrayList<>();
        for (Approval a : approvals) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", a.getId());
            map.put("type", a.getType());
            map.put("typeName", a.getTypeName());
            map.put("applicantId", a.getApplicantId());
            map.put("applicantName", a.getApplicantName());
            map.put("departmentName", a.getDepartmentName());
            map.put("status", a.getStatus());
            map.put("approverId", a.getApproverId());
            map.put("approverName", a.getApproverName());
            map.put("approvalComment", a.getApprovalComment());
            map.put("ccList", a.getCcList() != null && !a.getCcList().isEmpty() ? a.getCcList().split(",") : new String[]{});
            map.put("content", JSON.parse(a.getContent()));
            map.put("createTime", formatTime(a.getCreateTime()));
            map.put("updateTime", formatTime(a.getUpdateTime()));
            result.add(map);
        }
        return Result.data(result);
    }

    @ApiOperation("发起审批")
    @PostMapping("/create")
    public Result create(@RequestBody ApprovalCreateVo vo) {
        int userId = StpUtil.getLoginIdAsInt();
        User user = userService.getById(userId);

        Approval approval = new Approval();
        approval.setType(vo.getType());
        approval.setTypeName(vo.getTypeName());
        approval.setApplicantId(user.getId());
        approval.setApplicantName(user.getNickname());
        if (user.getDepartmentId() != null) {
            Department dept = departmentService.getById(user.getDepartmentId());
            approval.setDepartmentName(dept != null ? dept.getName() : "");
        }
        approval.setContent(JSON.toJSONString(vo.getContent()));
        approval.setStatus("pending");
        approval.setApprovalComment("");
        approval.setCcList(vo.getCcList() != null ? String.join(",", vo.getCcList()) : "");

        // 使用前端选择的审批人
        if (vo.getApproverId() != null) {
            User approver = userService.getById(vo.getApproverId());
            if (approver != null) {
                approval.setApproverId(approver.getId());
                approval.setApproverName(approver.getNickname());
            }
        }

        long now = System.currentTimeMillis() / 1000;
        approval.setCreateTime(now);
        approval.setUpdateTime(now);
        approvalService.save(approval);
        return Result.data(approval);
    }

    @ApiOperation("审批操作（同意/驳回）")
    @PostMapping("/approve")
    public Result approve(@RequestBody ApprovalApproveVo vo) {
        Approval approval = approvalService.getById(vo.getId());
        if (approval == null) return Result.error("审批单不存在");

        int userId = StpUtil.getLoginIdAsInt();
        if (approval.getApplicantId().equals(userId)) {
            return Result.error("不能审批自己的申请");
        }

        approval.setStatus(vo.getStatus());
        approval.setApprovalComment(vo.getComment() != null ? vo.getComment() : "");
        approval.setUpdateTime(System.currentTimeMillis() / 1000);
        approvalService.updateById(approval);
        return Result.ok("操作成功");
    }

    private String formatTime(Long timestamp) {
        if (timestamp == null || timestamp == 0) return "";
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new java.util.Date(timestamp * 1000));
    }
}
