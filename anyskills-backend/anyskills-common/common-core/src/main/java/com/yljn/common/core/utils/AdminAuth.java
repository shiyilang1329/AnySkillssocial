package com.yljn.common.core.utils;

import com.yljn.common.core.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 管理端权限校验工具。
 *
 * <p>拦截器（JwtAuthInterceptor）已根据 token 中的 role 区分「管理端」与「小程序用户」，
 * 并分别向 request 注入属性：
 * <ul>
 *   <li>管理端：adminId / adminRole（role: 1=超级管理员 2=普通管理员）</li>
 *   <li>小程序用户：userId</li>
 * </ul>
 * 因此管理端接口统一通过本工具取 adminId，不再依赖写死的 userId==0 哨兵。
 */
public class AdminAuth {

    /** 超级管理员 */
    public static final int ROLE_SUPER = 1;
    /** 普通管理员 */
    public static final int ROLE_NORMAL = 2;

    /** 校验管理端登录态，返回 adminId（任意角色）。无权限抛出 403 */
    public static Long requireAdmin(HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("adminId");
        if (adminId == null) {
            throw new BizException(403, "无管理端权限");
        }
        return adminId;
    }

    /** 校验超级管理员权限，返回 adminId。权限不足抛出 403 */
    public static Long requireSuperAdmin(HttpServletRequest request) {
        Long adminId = requireAdmin(request);
        Integer role = (Integer) request.getAttribute("adminRole");
        if (role == null || role != ROLE_SUPER) {
            throw new BizException(403, "需要超级管理员权限");
        }
        return adminId;
    }
}
