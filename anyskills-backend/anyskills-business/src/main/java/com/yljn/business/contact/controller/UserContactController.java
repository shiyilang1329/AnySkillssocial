package com.yljn.business.contact.controller;

import com.yljn.business.contact.domain.dto.UserContactDTO;
import com.yljn.business.contact.domain.vo.UserContactVO;
import com.yljn.business.contact.service.IUserContactService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户联系方式", description = "小程序端维护微信、QQ、手机、与你APP等联系方式")
@RestController
@RequestMapping("/api/contact")
public class UserContactController {

    @Autowired
    private IUserContactService userContactService;

    @Operation(summary = "我的联系方式")
    @GetMapping("/list")
    public Result<List<UserContactVO>> getMyContacts(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userContactService.getMyContacts(userId));
    }

    @Operation(summary = "新增联系方式")
    @PostMapping
    public Result<UserContactVO> createContact(@Validated @RequestBody UserContactDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("保存成功", userContactService.createContact(userId, dto));
    }

    @Operation(summary = "更新联系方式")
    @PutMapping("/{id}")
    public Result<UserContactVO> updateContact(@PathVariable("id") Long id,
                                               @Validated @RequestBody UserContactDTO dto,
                                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success("保存成功", userContactService.updateContact(userId, id, dto));
    }

    @Operation(summary = "删除联系方式")
    @DeleteMapping("/{id}")
    public Result<?> deleteContact(@PathVariable("id") Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userContactService.deleteContact(userId, id);
        return Result.success("已删除");
    }
}
