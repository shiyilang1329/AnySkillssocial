package com.yljn.system.controller;

import com.yljn.common.core.domain.Result;
import com.yljn.common.core.utils.AdminAuth;
import com.yljn.system.domain.dto.AdminLoginDTO;
import com.yljn.system.domain.dto.ChangePasswordDTO;
import com.yljn.system.domain.vo.LoginVO;
import com.yljn.system.service.IAdminAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端认证Controller。
 */
@Tag(name = "管理端认证", description = "管理端登录/改密")
@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {

    @Autowired
    private IAdminAuthService adminAuthService;

    @Operation(summary = "管理端登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody AdminLoginDTO dto) {
        LoginVO vo = adminAuthService.login(dto);
        return Result.success("登录成功", vo);
    }

    @Operation(summary = "修改密码")
    @PostMapping("/change-password")
    public Result<?> changePassword(@Valid @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        Long adminId = AdminAuth.requireAdmin(request);
        String token = adminAuthService.changePassword(adminId, dto.getOldPassword(), dto.getNewPassword());
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        return Result.success("密码修改成功", vo);
    }
}
