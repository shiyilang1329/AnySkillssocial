package com.yljn.business.message.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.domain.dto.AnnouncementDTO;
import com.yljn.business.message.domain.entity.Announcement;
import com.yljn.business.message.service.IAnnouncementService;
import com.yljn.common.core.domain.Result;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.system.service.IAdminOperationLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端系统公告Controller。仅超级管理员可访问。
 */
@Tag(name = "管理端-系统公告", description = "公告创建、编辑、发布群发、撤回与删除")
@RestController
@RequestMapping("/api/admin/announcement")
public class AdminAnnouncementController {

    @Autowired
    private IAnnouncementService announcementService;

    @Autowired
    private IAdminOperationLogService operationLogService;

    @Operation(summary = "公告列表")
    @GetMapping("/list")
    public Result<Page<Announcement>> list(
            @Parameter(description = "标题关键词") @RequestParam(value = "title", required = false) String title,
            @Parameter(description = "状态:0草稿 1已发布 2已撤回") @RequestParam(value = "status", required = false) Integer status,
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        requireSuperAdmin(request);
        return Result.success(announcementService.list(title, status, page, size));
    }

    @Operation(summary = "新建公告（草稿）")
    @PostMapping("/create")
    public Result<Announcement> create(
            @Parameter(description = "公告内容") @Valid @RequestBody AnnouncementDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        Announcement a = announcementService.create(adminId, dto);
        operationLogService.record(adminId, "公告管理", "新建公告", "announcement", a.getId(), "title=" + dto.getTitle());
        return Result.success(a);
    }

    @Operation(summary = "编辑公告（仅草稿）")
    @PutMapping("/{id}")
    public Result<Announcement> update(
            @Parameter(description = "公告ID") @PathVariable("id") Long id,
            @Parameter(description = "公告内容") @Valid @RequestBody AnnouncementDTO dto,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        Announcement a = announcementService.update(adminId, id, dto);
        operationLogService.record(adminId, "公告管理", "编辑公告", "announcement", id, "title=" + dto.getTitle());
        return Result.success(a);
    }

    @Operation(summary = "发布并群发", description = "按推送范围向目标用户消息箱扇出消息")
    @PostMapping("/{id}/publish")
    public Result<Announcement> publish(
            @Parameter(description = "公告ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        Announcement a = announcementService.publish(adminId, id);
        operationLogService.record(adminId, "公告管理", "发布公告", "announcement", id, "pushCount=" + a.getPushCount());
        return Result.success(a);
    }

    @Operation(summary = "撤回公告", description = "已送达的用户消息不再撤回")
    @PostMapping("/{id}/offline")
    public Result<?> offline(
            @Parameter(description = "公告ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        announcementService.offline(adminId, id);
        operationLogService.record(adminId, "公告管理", "撤回公告", "announcement", id, "");
        return Result.success("已撤回");
    }

    @Operation(summary = "删除公告", description = "已发布公告需先撤回")
    @DeleteMapping("/{id}")
    public Result<?> delete(
            @Parameter(description = "公告ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long adminId = requireSuperAdmin(request);
        announcementService.delete(adminId, id);
        operationLogService.record(adminId, "公告管理", "删除公告", "announcement", id, "");
        return Result.success("已删除");
    }

    private Long requireSuperAdmin(HttpServletRequest request) {
        return AdminAuth.requireSuperAdmin(request);
    }
}
