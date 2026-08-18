package com.yljn.business.message.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.domain.dto.AnnouncementDTO;
import com.yljn.business.message.domain.entity.Announcement;

/**
 * 系统公告服务。
 */
public interface IAnnouncementService {

    /** 公告列表（按标题模糊、状态筛选，时间倒序） */
    Page<Announcement> list(String title, Integer status, int page, int size);

    /** 新建草稿 */
    Announcement create(Long adminId, AnnouncementDTO dto);

    /** 编辑草稿 */
    Announcement update(Long adminId, Long id, AnnouncementDTO dto);

    /** 发布并群发：向目标用户消息箱扇出消息，状态置为已发布 */
    Announcement publish(Long adminId, Long id);

    /** 撤回已发布公告（已送达的消息不再撤回） */
    void offline(Long adminId, Long id);

    /** 删除公告（草稿或已撤回可删；已发布删除不会影响已送达消息） */
    void delete(Long adminId, Long id);
}
