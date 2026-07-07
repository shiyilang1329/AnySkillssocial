package com.yljn.business.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.search.domain.vo.SearchUserVO;
import com.yljn.business.search.domain.vo.UserPublicProfileVO;
import com.yljn.business.search.service.ISearchService;
import com.yljn.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "全局搜索", description = "小程序首页搜索")
@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private ISearchService searchService;

    @Operation(summary = "搜索用户")
    @GetMapping("/users")
    public Result<Page<SearchUserVO>> searchUsers(
            @Parameter(description = "关键词") @RequestParam("keyword") String keyword,
            @Parameter(description = "页码") @RequestParam(value = "page", defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(value = "size", defaultValue = "10") Integer size,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(searchService.searchUsers(userId, keyword, page, size));
    }

    @Operation(summary = "用户公开主页")
    @GetMapping("/users/{id}/profile")
    public Result<UserPublicProfileVO> getUserPublicProfile(
            @Parameter(description = "用户ID") @PathVariable("id") Long id,
            HttpServletRequest request
    ) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(searchService.getUserPublicProfile(userId, id));
    }
}
