package com.yljn.business.moment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.block.service.IUserBlockService;
import com.yljn.business.moment.domain.dto.AdminMomentStatusDTO;
import com.yljn.business.moment.domain.dto.MomentCommentDTO;
import com.yljn.business.moment.domain.dto.MomentPublishDTO;
import com.yljn.business.moment.domain.dto.MomentRewardDTO;
import com.yljn.business.moment.domain.entity.Comment;
import com.yljn.business.moment.domain.entity.LikeRecord;
import com.yljn.business.moment.domain.entity.Moment;
import com.yljn.business.moment.domain.entity.RewardRecord;
import com.yljn.business.moment.domain.vo.MomentCommentVO;
import com.yljn.business.moment.domain.vo.MomentVO;
import com.yljn.business.moment.mapper.CommentMapper;
import com.yljn.business.moment.mapper.LikeRecordMapper;
import com.yljn.business.moment.mapper.MomentMapper;
import com.yljn.business.moment.mapper.RewardRecordMapper;
import com.yljn.business.moment.service.IMomentService;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.safety.ContentSafetyService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MomentServiceImpl implements IMomentService {

    private static final int TARGET_TYPE_MOMENT = 1;

    @Autowired
    private MomentMapper momentMapper;

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private RewardRecordMapper rewardRecordMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IUserBlockService userBlockService;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private ContentSafetyService contentSafetyService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, MomentPublishDTO dto) {
        boolean noContent = !StringUtils.hasText(dto.getContent());
        boolean noImages = dto.getImages() == null || dto.getImages().isEmpty();
        if (noContent && noImages) {
            throw new BizException("请填写动态内容或上传图片");
        }
        contentSafetyService.check("动态内容", dto.getContent());
        Moment moment = new Moment();
        moment.setUserId(userId);
        moment.setContent(StringUtils.hasText(dto.getContent()) ? dto.getContent().trim() : "");
        moment.setImages(noImages ? null : String.join(",", dto.getImages()));
        boolean noTags = dto.getTags() == null || dto.getTags().isEmpty();
        moment.setTags(noTags ? null : String.join(",", dto.getTags()));
        moment.setLocation(StringUtils.hasText(dto.getLocation()) ? dto.getLocation().trim() : null);
        moment.setLikeCount(0);
        moment.setCommentCount(0);
        moment.setRewardCount(0);
        moment.setStatus(1);
        moment.setDeleted(0);
        momentMapper.insert(moment);
        return moment.getId();
    }

    @Override
    public Page<MomentVO> getList(Long userId, Integer page, Integer size) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 10 : Math.min(size, 50);
        Page<Moment> momentPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Moment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Moment::getStatus, 1)
                .eq(Moment::getDeleted, 0);
        if (userId != null) {
            wrapper.notInSql(Moment::getUserId, "select blocked_id from user_block where user_id = " + userId)
                    .notInSql(Moment::getUserId, "select user_id from user_block where blocked_id = " + userId);
        }
        wrapper.orderByDesc(Moment::getCreateTime);

        Page<Moment> result = momentMapper.selectPage(momentPage, wrapper);
        Page<MomentVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(toVOList(userId, result.getRecords()));
        return voPage;
    }

    @Override
    public MomentVO getDetail(Long userId, Long id) {
        Moment moment = getVisibleMoment(userId, id);
        return toVO(userId, moment, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleLike(Long userId, Long id) {
        Moment moment = getVisibleMoment(userId, id);
        LikeRecord existing = likeRecordMapper.selectOne(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getTargetType, TARGET_TYPE_MOMENT)
                .eq(LikeRecord::getTargetId, id));
        if (existing != null) {
            likeRecordMapper.deleteById(existing.getId());
            moment.setLikeCount(Math.max(0, safeCount(moment.getLikeCount()) - 1));
            momentMapper.updateById(moment);
            return false;
        }
        LikeRecord record = new LikeRecord();
        record.setUserId(userId);
        record.setTargetType(TARGET_TYPE_MOMENT);
        record.setTargetId(id);
        likeRecordMapper.insert(record);
        moment.setLikeCount(safeCount(moment.getLikeCount()) + 1);
        momentMapper.updateById(moment);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MomentCommentVO comment(Long userId, Long id, MomentCommentDTO dto) {
        Moment moment = getVisibleMoment(userId, id);
        contentSafetyService.check("评论内容", dto.getContent());
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setTargetType(TARGET_TYPE_MOMENT);
        comment.setTargetId(id);
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setContent(dto.getContent().trim());
        comment.setLikeCount(0);
        comment.setDeleted(0);
        commentMapper.insert(comment);

        moment.setCommentCount(safeCount(moment.getCommentCount()) + 1);
        momentMapper.updateById(moment);
        return toCommentVO(comment, userMapper.selectById(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reward(Long userId, Long id, MomentRewardDTO dto) {
        Moment moment = getVisibleMoment(userId, id);
        if (userId.equals(moment.getUserId())) {
            throw new BizException("不能打赏自己");
        }
        BigDecimal amount = dto.getAmount();
        accountService.debitCash(userId, amount, "moment_reward", id, "打赏动态");
        accountService.creditPoints(moment.getUserId(), amount, "moment_reward_income", id, "动态收到打赏");

        RewardRecord record = new RewardRecord();
        record.setFromUserId(userId);
        record.setToUserId(moment.getUserId());
        record.setTargetType(TARGET_TYPE_MOMENT);
        record.setTargetId(id);
        record.setAmount(amount);
        rewardRecordMapper.insert(record);

        moment.setRewardCount(safeCount(moment.getRewardCount()) + 1);
        momentMapper.updateById(moment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId, Long id) {
        Moment moment = momentMapper.selectById(id);
        if (moment == null || moment.getDeleted() != null && moment.getDeleted() == 1) {
            throw new BizException("动态不存在");
        }
        if (!userId.equals(moment.getUserId())) {
            throw new BizException("无权删除该动态");
        }
        moment.setDeleted(1);
        momentMapper.updateById(moment);
    }

    @Override
    public Page<MomentVO> getAdminList(Integer page, Integer size, Integer status, Long userId, String keyword) {
        if (status != null && status != 0 && status != 1) {
            throw new BizException("动态状态参数错误");
        }
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 10 : Math.min(size, 100);
        Page<Moment> momentPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Moment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Moment::getDeleted, 0);
        if (status != null) {
            wrapper.eq(Moment::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(Moment::getUserId, userId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Moment::getContent, keyword.trim());
        }
        wrapper.orderByDesc(Moment::getCreateTime);

        Page<Moment> result = momentMapper.selectPage(momentPage, wrapper);
        Page<MomentVO> voPage = new Page<>(safePage, safeSize, result.getTotal());
        voPage.setRecords(toVOList(null, result.getRecords()));
        return voPage;
    }

    @Override
    public MomentVO getAdminDetail(Long id) {
        Moment moment = momentMapper.selectById(id);
        if (moment == null || safeCount(moment.getDeleted()) == 1) {
            throw new BizException("动态不存在");
        }
        return toVO(null, moment, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdminStatus(Long id, AdminMomentStatusDTO dto) {
        Integer targetStatus = dto.getStatus();
        if (targetStatus == null || targetStatus != 0 && targetStatus != 1) {
            throw new BizException("动态状态参数错误");
        }
        Moment moment = momentMapper.selectById(id);
        if (moment == null || safeCount(moment.getDeleted()) == 1) {
            throw new BizException("动态不存在");
        }
        moment.setStatus(targetStatus);
        int rows = momentMapper.updateById(moment);
        if (rows == 0) {
            throw new BizException("动态状态更新失败，请重试");
        }
    }

    private Moment getVisibleMoment(Long userId, Long id) {
        Moment moment = momentMapper.selectById(id);
        if (moment == null || safeCount(moment.getDeleted()) == 1 || safeCount(moment.getStatus()) != 1) {
            throw new BizException("动态不存在");
        }
        if (userId != null && userBlockService.isBlockedBetween(userId, moment.getUserId())) {
            throw new BizException("动态不存在");
        }
        return moment;
    }

    private List<MomentVO> toVOList(Long currentUserId, List<Moment> moments) {
        if (moments == null || moments.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = moments.stream().map(Moment::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
        return moments.stream().map(moment -> toVO(currentUserId, moment, false, userMap)).toList();
    }

    private MomentVO toVO(Long currentUserId, Moment moment, boolean fullComments) {
        User user = userMapper.selectById(moment.getUserId());
        return toVO(currentUserId, moment, fullComments, Map.of(moment.getUserId(), user));
    }

    private MomentVO toVO(Long currentUserId, Moment moment, boolean fullComments, Map<Long, User> userMap) {
        User user = userMap.get(moment.getUserId());
        MomentVO vo = new MomentVO();
        vo.setId(moment.getId());
        vo.setUserId(moment.getUserId());
        vo.setUserNickname(user == null ? "用户" : user.getNickname());
        vo.setUserAvatar(user == null ? null : user.getAvatar());
        vo.setAvatarText(avatarText(vo.getUserNickname()));
        vo.setMemberLevel(user == null ? 0 : user.getMemberLevel());
        vo.setContent(moment.getContent());
        vo.setImages(splitImages(moment.getImages()));
        vo.setTags(splitTags(moment.getTags()));
        vo.setLocation(moment.getLocation());
        vo.setLikeCount(safeCount(moment.getLikeCount()));
        vo.setCommentCount(safeCount(moment.getCommentCount()));
        vo.setRewardCount(safeCount(moment.getRewardCount()));
        vo.setStatus(safeCount(moment.getStatus()));
        vo.setDeleted(safeCount(moment.getDeleted()));
        vo.setLiked(isLiked(currentUserId, moment.getId()));
        vo.setCreateTime(moment.getCreateTime());
        vo.setComments(loadComments(moment.getId(), fullComments ? 20 : 3));
        return vo;
    }

    private boolean isLiked(Long userId, Long momentId) {
        if (userId == null) {
            return false;
        }
        Long count = likeRecordMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, userId)
                .eq(LikeRecord::getTargetType, TARGET_TYPE_MOMENT)
                .eq(LikeRecord::getTargetId, momentId));
        return count != null && count > 0;
    }

    private List<MomentCommentVO> loadComments(Long momentId, int limit) {
        List<Comment> comments = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTargetType, TARGET_TYPE_MOMENT)
                .eq(Comment::getTargetId, momentId)
                .eq(Comment::getDeleted, 0)
                .orderByAsc(Comment::getCreateTime)
                .last("limit " + limit));
        if (comments.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = comments.stream().map(Comment::getUserId).distinct().toList();
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
        return comments.stream().map(comment -> toCommentVO(comment, userMap.get(comment.getUserId()))).toList();
    }

    private MomentCommentVO toCommentVO(Comment comment, User user) {
        MomentCommentVO vo = new MomentCommentVO();
        vo.setId(comment.getId());
        vo.setUserId(comment.getUserId());
        vo.setUserNickname(user == null ? "用户" : user.getNickname());
        vo.setUserAvatar(user == null ? null : user.getAvatar());
        vo.setAvatarText(avatarText(vo.getUserNickname()));
        vo.setParentId(comment.getParentId());
        vo.setContent(comment.getContent());
        vo.setLikeCount(safeCount(comment.getLikeCount()));
        vo.setCreateTime(comment.getCreateTime());
        return vo;
    }

    private List<String> splitImages(String images) {
        if (!StringUtils.hasText(images)) {
            return List.of();
        }
        return Arrays.stream(images.split(",")).filter(StringUtils::hasText).toList();
    }

    private List<String> splitTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return List.of();
        }
        return Arrays.stream(tags.split(",")).filter(StringUtils::hasText).toList();
    }

    private String avatarText(String nickname) {
        return StringUtils.hasText(nickname) ? nickname.substring(0, 1) : "用";
    }

    private int safeCount(Integer value) {
        return value == null ? 0 : Math.max(0, value);
    }
}
