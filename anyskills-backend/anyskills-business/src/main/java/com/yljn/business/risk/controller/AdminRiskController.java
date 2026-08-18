package com.yljn.business.risk.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.yljn.business.risk.domain.entity.RiskRecord;
import com.yljn.business.risk.domain.vo.RiskScanResult;
import com.yljn.business.risk.service.IAdminRiskService;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.common.core.domain.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 风控/刷单检测管理台接口
 */
@RestController
@RequestMapping("/api/admin/risk")
public class AdminRiskController {

    @Autowired
    private IAdminRiskService adminRiskService;

    /** 风控记录列表(所有管理员可见) */
    @GetMapping("/list")
    public Result list(@RequestParam(value = "ruleCode", required = false) String ruleCode,
                  @RequestParam(value = "status", required = false) Integer status,
                  @RequestParam(value = "level", required = false) Integer level,
                  @RequestParam(value = "keyword", required = false) String keyword,
                  @RequestParam(value = "page", defaultValue = "1") Integer page,
                  @RequestParam(value = "size", defaultValue = "10") Integer size,
                  HttpServletRequest request) {
        AdminAuth.requireAdmin(request);
        IPage<RiskRecord> data = adminRiskService.listRecords(ruleCode, status, level, keyword, page, size);
        return Result.success(data);
    }

    /** 风控记录详情(所有管理员可见) */
    @GetMapping("/{id}")
    public Result detail(@PathVariable Long id, HttpServletRequest request) {
        AdminAuth.requireAdmin(request);
        return Result.success(adminRiskService.getDetail(id));
    }

    /** 处理风控记录: action=1已处理(标记违规) action=2已忽略 */
    @PostMapping("/{id}/handle")
    public Result handle(@PathVariable Long id,
                    @RequestParam(value = "action") Integer action,
                    @RequestParam(value = "remark", required = false) String remark,
                    HttpServletRequest request) {
        AdminAuth.requireAdmin(request);
        Long adminId = (Long) request.getAttribute("adminId");
        adminRiskService.handle(id, action, remark, adminId);
        return Result.success("操作成功");
    }

    /** 手动触发风控扫描(超管) */
    @PostMapping("/scan")
    public Result scan(HttpServletRequest request) {
        AdminAuth.requireSuperAdmin(request);
        RiskScanResult result = adminRiskService.scan();
        return Result.success(result);
    }
}
