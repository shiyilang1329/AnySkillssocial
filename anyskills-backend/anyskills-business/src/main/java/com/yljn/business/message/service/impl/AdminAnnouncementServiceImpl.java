package com.yljn.business.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.demand.domain.entity.Demand;
import com.yljn.business.demand.mapper.DemandMapper;
import com.yljn.business.message.domain.dto.AnnouncementDTO;
import com.yljn.business.message.domain.entity.Announcement;
import com.yljn.business.message.domain.entity.Message;
import com.yljn.business.message.mapper.AnnouncementMapper;
import com.yljn.business.message.mapper.MessageMapper;
import com.yljn.business.message.service.IAnnouncementService;
import com.yljn.business.service.domain.entity.SkillService;
import com.yljn.business.service.mapper.SkillServiceMapper;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统公告服务实现。
 */
@Service
public class AdminAnnouncementServiceImpl implements IAnnouncementService {

    private static final int MESSAGE_CONTENT_MAX = 1000;
    private static final int FANOUT_CHUNK = 200;

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private DemandMapper demandMapper;

    @Autowired
    private SkillServiceMapper skillServiceMapper;

    @Override
    public Page<Announcement> list(String title, Integer status, int page, int size) {
        if (status != null && (status < 0 || status > 2)) {
            throw new BizException("公告状态参数错误");
        }
        int safePage = page < 1 ? 1 : page;
        int safeSize = Math.min(size < 1 ? 10 : size, 50);
        Page<Announcement> pageReq = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(title)) {
            wrapper.like(Announcement::getTitle, title.trim());
        }
        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }
        wrapper.orderByDesc(Announcement::getCreateTime);
        return announcementMapper.selectPage(pageReq, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Announcement create(Long adminId, AnnouncementDTO dto) {
        Announcement a = new Announcement();
        a.setTitle(dto.getTitle().trim());
        a.setContent(dto.getContent().trim());
        a.setCategory(dto.getCategory());
        a.setTarget(dto.getTarget());
        a.setLink(StringUtils.hasText(dto.getLink()) ? dto.getLink().trim() : null);
        a.setStatus(0);
        a.setPushCount(0);
        a.setAdminId(adminId);
        announcementMapper.insert(a);
        return a;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Announcement update(Long adminId, Long id, AnnouncementDTO dto) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) {
            throw new BizException("公告不存在");
        }
        if (a.getStatus() != 0) {
            throw new BizException("仅草稿状态可编辑");
        }
        a.setTitle(dto.getTitle().trim());
        a.setContent(dto.getContent().trim());
        a.setCategory(dto.getCategory());
        a.setTarget(dto.getTarget());
        a.setLink(StringUtils.hasText(dto.getLink()) ? dto.getLink().trim() : null);
        a.setAdminId(adminId);
        announcementMapper.updateById(a);
        return a;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Announcement publish(Long adminId, Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) {
            throw new BizException("公告不存在");
        }
        if (a.getStatus() == 1) {
            throw new BizException("该公告已发布");
        }
        if (a.getStatus() == 2) {
            throw new BizException("已撤回的公告不可再次发布，请新建或复制内容");
        }
        List<Long> userIds = resolveTargetUserIds(a.getTarget());
        fanoutMessages(a, userIds);
        a.setStatus(1);
        a.setPushCount(userIds.size());
        a.setPublishTime(LocalDateTime.now());
        a.setAdminId(adminId);
        announcementMapper.updateById(a);
        return a;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long adminId, Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) {
            throw new BizException("公告不存在");
        }
        if (a.getStatus() != 1) {
            throw new BizException("仅已发布公告可撤回");
        }
        a.setStatus(2);
        announcementMapper.updateById(a);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long adminId, Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) {
            throw new BizException("公告不存在");
        }
        if (a.getStatus() == 1) {
            throw new BizException("已发布公告请先撤回再删除");
        }
        announcementMapper.deleteById(id);
    }

    private List<Long> resolveTargetUserIds(Integer target) {
        List<Object> objs;
        if (target != null && target == 2) {
            objs = demandMapper.selectObjs(new LambdaQueryWrapper<Demand>()
                    .select(Demand::getUserId)
                    .groupBy(Demand::getUserId));
        } else if (target != null && target == 3) {
            objs = skillServiceMapper.selectObjs(new LambdaQueryWrapper<SkillService>()
                    .select(SkillService::getUserId)
                    .groupBy(SkillService::getUserId));
        } else {
            objs = userMapper.selectObjs(new LambdaQueryWrapper<User>()
                    .select(User::getId)
                    .eq(User::getStatus, 1)
                    .eq(User::getDeleted, 0));
        }
        return objs.stream()
                .filter(o -> o != null)
                .map(o -> ((Number) o).longValue())
                .distinct()
                .collect(Collectors.toList());
    }

    private void fanoutMessages(Announcement a, List<Long> userIds) {
        if (userIds.isEmpty()) {
            return;
        }
        String content = truncate(a.getContent(), MESSAGE_CONTENT_MAX);
        List<Message> batch = new ArrayList<>(FANOUT_CHUNK);
        for (Long userId : userIds) {
            Message m = new Message();
            m.setUserId(userId);
            m.setType(6);
            m.setTitle(a.getTitle());
            m.setContent(content);
            m.setLink(a.getLink());
            m.setIsRead(0);
            batch.add(m);
            if (batch.size() >= FANOUT_CHUNK) {
                flushBatch(batch);
            }
        }
        flushBatch(batch);
    }

    private void flushBatch(List<Message> batch) {
        if (batch.isEmpty()) {
            return;
        }
        for (Message m : batch) {
            messageMapper.insert(m);
        }
        batch.clear();
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return null;
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
