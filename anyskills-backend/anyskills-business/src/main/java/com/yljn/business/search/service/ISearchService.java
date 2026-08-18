package com.yljn.business.search.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.search.domain.vo.SearchUserVO;
import com.yljn.business.search.domain.vo.UserPublicProfileVO;

public interface ISearchService {

    Page<SearchUserVO> searchUsers(Long currentUserId, String keyword, Integer page, Integer size);

    UserPublicProfileVO getUserPublicProfile(Long currentUserId, Long targetUserId);
}
