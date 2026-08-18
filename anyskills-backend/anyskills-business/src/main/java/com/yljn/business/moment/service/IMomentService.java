package com.yljn.business.moment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.moment.domain.dto.AdminMomentStatusDTO;
import com.yljn.business.moment.domain.dto.MomentCommentDTO;
import com.yljn.business.moment.domain.dto.MomentPublishDTO;
import com.yljn.business.moment.domain.dto.MomentRewardDTO;
import com.yljn.business.moment.domain.vo.MomentCommentVO;
import com.yljn.business.moment.domain.vo.MomentVO;

public interface IMomentService {

    Long publish(Long userId, MomentPublishDTO dto);

    Page<MomentVO> getList(Long userId, Integer page, Integer size);

    MomentVO getDetail(Long userId, Long id);

    boolean toggleLike(Long userId, Long id);

    MomentCommentVO comment(Long userId, Long id, MomentCommentDTO dto);

    void reward(Long userId, Long id, MomentRewardDTO dto);

    void delete(Long userId, Long id);

    Page<MomentVO> getAdminList(Integer page, Integer size, Integer status, Long userId, String keyword);

    MomentVO getAdminDetail(Long id);

    void updateAdminStatus(Long id, AdminMomentStatusDTO dto);
}
