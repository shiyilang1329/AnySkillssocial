package com.yljn.business.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yljn.business.message.service.IMessageService;
import com.yljn.business.order.domain.entity.Order;
import com.yljn.business.order.mapper.OrderMapper;
import com.yljn.business.payment.domain.entity.AccountFlow;
import com.yljn.business.payment.mapper.AccountFlowMapper;
import com.yljn.business.payment.service.IAccountService;
import com.yljn.business.privilege.domain.entity.UnlockRecord;
import com.yljn.business.privilege.domain.entity.UserRights;
import com.yljn.business.privilege.mapper.UnlockRecordMapper;
import com.yljn.business.privilege.mapper.UserRightsMapper;
import com.yljn.business.privilege.service.IRightsFlowService;
import com.yljn.business.report.domain.dto.AdminReportAuditDTO;
import com.yljn.business.report.domain.dto.OrderAppealDTO;
import com.yljn.business.report.domain.dto.UserReportDTO;
import com.yljn.business.report.domain.entity.Report;
import com.yljn.business.report.domain.vo.ReportVO;
import com.yljn.business.report.mapper.ReportMapper;
import com.yljn.business.report.service.IReportService;
import com.yljn.business.order.service.IOrderService;
import com.yljn.common.core.exception.BizException;
import com.yljn.system.domain.entity.User;
import com.yljn.system.mapper.UserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 举报/申诉服务实现。
 */
@Service
public class ReportServiceImpl implements IReportService {

    private static final int TARGET_TYPE_ORDER = 3;
    private static final int TARGET_TYPE_USER = 1;
    private static final int MESSAGE_TYPE_SYSTEM = 1;
    private static final int REPORT_TYPE_CONTACT_ISSUE = 1;
    private static final int SERVICE_ORDER = 2;
    private static final int SERVICE_CONTACT_SCENE = 3;

    @Autowired
    private ReportMapper reportMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private IMessageService messageService;

    @Autowired
    private UnlockRecordMapper unlockRecordMapper;

    @Autowired
    private AccountFlowMapper accountFlowMapper;

    @Autowired
    private IAccountService accountService;

    @Autowired
    private UserRightsMapper userRightsMapper;

    @Autowired
    private IRightsFlowService rightsFlowService;

    @Autowired
    private IOrderService orderService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitOrderAppeal(Long userId, OrderAppealDTO dto) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!order.getDemanderId().equals(userId) && !order.getProviderId().equals(userId)) {
            throw new BizException("无权申诉该订单");
        }
        int orderStatus = order.getStatus() == null ? -1 : order.getStatus();
        if (orderStatus != 2 && orderStatus != 4 && orderStatus != 5) {
            throw new BizException("当前订单状态暂不支持申诉");
        }

        Long pendingCount = reportMapper.selectCount(new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, userId)
                .eq(Report::getTargetType, TARGET_TYPE_ORDER)
                .eq(Report::getTargetId, dto.getOrderId())
                .eq(Report::getStatus, 0));
        if (pendingCount > 0) {
            throw new BizException("该订单已有待处理申诉");
        }
        if (dto.getType() != null && dto.getType() == REPORT_TYPE_CONTACT_ISSUE) {
            if (dto.getImages() == null || dto.getImages().isEmpty()) {
                throw new BizException("联系方式异常申诉需上传截图凭证");
            }
            Long acceptedCount = reportMapper.selectCount(new LambdaQueryWrapper<Report>()
                    .eq(Report::getReporterId, userId)
                    .eq(Report::getTargetType, TARGET_TYPE_ORDER)
                    .eq(Report::getTargetId, dto.getOrderId())
                    .eq(Report::getType, REPORT_TYPE_CONTACT_ISSUE)
                    .eq(Report::getStatus, 1));
            if (acceptedCount > 0) {
                throw new BizException("该订单联系方式异常申诉已处理");
            }
        }

        Long reportedId = order.getDemanderId().equals(userId) ? order.getProviderId() : order.getDemanderId();
        Report report = new Report();
        report.setReporterId(userId);
        report.setReportedId(reportedId);
        report.setTargetType(TARGET_TYPE_ORDER);
        report.setTargetId(order.getId());
        report.setType(dto.getType());
        report.setContent(dto.getContent());
        report.setImages(dto.getImages() == null || dto.getImages().isEmpty() ? null : String.join(",", dto.getImages()));
        report.setStatus(0);
        reportMapper.insert(report);

        messageService.createMessage(
                reportedId,
                MESSAGE_TYPE_SYSTEM,
                "订单收到申诉",
                "订单 " + order.getOrderNo() + " 收到对方申诉，请留意平台处理。",
                "/pages/order/detail?id=" + order.getId()
        );

        return report.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitUserReport(Long userId, UserReportDTO dto) {
        if (userId.equals(dto.getReportedId())) {
            throw new BizException("不能举报自己");
        }
        User reported = userMapper.selectById(dto.getReportedId());
        if (reported == null || reported.getStatus() == null || reported.getStatus() != 1) {
            throw new BizException("被举报用户不存在");
        }
        if (dto.getType() != null && dto.getType() == REPORT_TYPE_CONTACT_ISSUE
                && (dto.getImages() == null || dto.getImages().isEmpty())) {
            throw new BizException("联系方式异常举报需上传截图凭证");
        }

        Long pendingCount = reportMapper.selectCount(new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, userId)
                .eq(Report::getReportedId, dto.getReportedId())
                .eq(Report::getTargetType, TARGET_TYPE_USER)
                .eq(Report::getStatus, 0));
        if (pendingCount > 0) {
            throw new BizException("已提交过待处理举报");
        }

        Report report = new Report();
        report.setReporterId(userId);
        report.setReportedId(dto.getReportedId());
        report.setTargetType(TARGET_TYPE_USER);
        report.setTargetId(dto.getReportedId());
        report.setType(dto.getType());
        report.setContent(dto.getContent());
        report.setImages(dto.getImages() == null || dto.getImages().isEmpty() ? null : String.join(",", dto.getImages()));
        report.setStatus(0);
        reportMapper.insert(report);

        messageService.createMessage(
                dto.getReportedId(),
                MESSAGE_TYPE_SYSTEM,
                "收到用户举报",
                "平台收到与你相关的用户举报，请留意平台处理。",
                "/pages/message/message"
        );
        return report.getId();
    }

    @Override
    public Page<ReportVO> getMyReports(Long userId, Integer page, Integer size, Integer status) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 50);
        validateReportStatus(status);
        Page<Report> reportPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getReporterId, userId);
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreateTime);
        return convertPage(reportMapper.selectPage(reportPage, wrapper), safePage, safeSize);
    }

    @Override
    public Page<ReportVO> getAdminReports(Integer page, Integer size, Integer status, Integer targetType, Long userId) {
        int safePage = normalizePage(page);
        int safeSize = normalizeSize(size, 100);
        validateReportStatus(status);
        validateTargetType(targetType);
        Page<Report> reportPage = new Page<>(safePage, safeSize);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        if (targetType != null) {
            wrapper.eq(Report::getTargetType, targetType);
        }
        if (userId != null) {
            wrapper.and(item -> item.eq(Report::getReporterId, userId).or().eq(Report::getReportedId, userId));
        }
        wrapper.orderByDesc(Report::getCreateTime);
        return convertPage(reportMapper.selectPage(reportPage, wrapper), safePage, safeSize);
    }

    @Override
    public ReportVO getAdminReportDetail(Long id) {
        Report report = reportMapper.selectById(id);
        if (report == null) {
            throw new BizException("举报/申诉记录不存在");
        }
        return convertToVO(report);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReport(Long id, AdminReportAuditDTO dto) {
        Report report = reportMapper.selectById(id);
        if (report == null) {
            throw new BizException("举报/申诉记录不存在");
        }
        if (report.getStatus() == null || report.getStatus() != 0) {
            throw new BizException("该举报/申诉已处理");
        }
        Order order = null;
        if (report.getTargetType() != null && report.getTargetType() == TARGET_TYPE_ORDER) {
            order = orderMapper.selectById(report.getTargetId());
        }
        report.setStatus(dto.getStatus());
        report.setAuditRemark(dto.getAuditRemark());
        reportMapper.updateById(report);

        String compensationText = "";
        if (dto.getStatus() == 1 && report.getType() != null && report.getType() == REPORT_TYPE_CONTACT_ISSUE) {
            compensationText = compensateContactIssue(report, order);
        }

        // 服务类争议（中介/诱导、服务违规、订单争议）申诉成立：自动按服务方违约处理，
        // 释放需求方冻结金额并退款、返还解锁权益、累加服务方违约次数，闭合“申诉→退款”缺口。
        // 仅当申诉人为需求方（付款方）且订单未结算(status<3)时生效；已取消/已违约(status>=3)不再重复财务处理。
        // 若申诉人为服务方，则不动财务，订单仍按正常流程结算给服务方（对称处理属更大范围方案）。
        if (dto.getStatus() == 1
                && order != null
                && report.getType() != null && report.getType() != REPORT_TYPE_CONTACT_ISSUE
                && report.getReporterId() != null && report.getReporterId().equals(order.getDemanderId())
                && order.getStatus() != null && order.getStatus() < 3) {
            orderService.handleProviderViolation(order.getId(), dto.getAuditRemark());
            compensationText = "，订单已按服务方违约处理并退款给需求方";
        }

        messageService.createMessage(
                report.getReporterId(),
                MESSAGE_TYPE_SYSTEM,
                "举报/申诉处理完成",
                "你的举报/申诉已处理，结果：" + resolveStatusText(dto.getStatus()) + compensationText,
                report.getTargetType() != null && report.getTargetType() == TARGET_TYPE_ORDER
                        ? "/pages/order/detail?id=" + report.getTargetId()
                        : "/pages/report/list"
        );
    }

    private String compensateContactIssue(Report report, Order order) {
        if (order == null || order.getOrderType() == null || order.getOrderType() != SERVICE_ORDER) {
            return "";
        }

        UnlockRecord unlockRecord = unlockRecordMapper.selectOne(new LambdaQueryWrapper<UnlockRecord>()
                .eq(UnlockRecord::getUserId, report.getReporterId())
                .eq(UnlockRecord::getTargetUserId, report.getReportedId())
                .eq(UnlockRecord::getScene, SERVICE_CONTACT_SCENE)
                .eq(UnlockRecord::getRefId, order.getSourceId())
                .last("limit 1"));
        if (unlockRecord == null) {
            return "";
        }

        int costRights = unlockRecord.getCostRights() == null ? 0 : unlockRecord.getCostRights();
        if (costRights > 0) {
            refundUnlockRights(report, order, costRights);
            return "，已返还联系方式解锁权益 " + costRights + " 次";
        }

        AccountFlow contactUnlockFlow = accountFlowMapper.selectOne(new LambdaQueryWrapper<AccountFlow>()
                .eq(AccountFlow::getUserId, report.getReporterId())
                .eq(AccountFlow::getAccountType, 1)
                .eq(AccountFlow::getFlowType, 2)
                .eq(AccountFlow::getBizType, "service_contact_unlock")
                .eq(AccountFlow::getRefId, order.getSourceId())
                .orderByDesc(AccountFlow::getCreateTime)
                .last("limit 1"));
        if (contactUnlockFlow == null || contactUnlockFlow.getAmount() == null
                || contactUnlockFlow.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "";
        }

        accountService.creditCash(
                report.getReporterId(),
                contactUnlockFlow.getAmount(),
                "service_contact_refund",
                report.getId(),
                "联系方式异常申诉成立，退回解锁费用：" + order.getOrderNo()
        );
        return "，已退回现金 " + contactUnlockFlow.getAmount() + " 元";
    }

    private void refundUnlockRights(Report report, Order order, int costRights) {
        UserRights rights = userRightsMapper.selectOne(new LambdaQueryWrapper<UserRights>()
                .eq(UserRights::getUserId, report.getReporterId()));
        if (rights == null) {
            rights = new UserRights();
            rights.setUserId(report.getReporterId());
            rights.setPublishCount(0);
            rights.setBrowseCount(0);
            rights.setUnlockCount(0);
            rights.setGeneralCount(0);
            rights.setTopCount(0);
            userRightsMapper.insert(rights);
        }
        rights.setUnlockCount((rights.getUnlockCount() == null ? 0 : rights.getUnlockCount()) + costRights);
        userRightsMapper.updateById(rights);
        rightsFlowService.record(
                report.getReporterId(),
                3,
                1,
                costRights,
                rights.getUnlockCount(),
                "service_contact_refund",
                report.getId(),
                "联系方式异常申诉成立，返还解锁权益：" + order.getOrderNo()
        );
    }

    private Page<ReportVO> convertPage(Page<Report> result, Integer page, Integer size) {
        Page<ReportVO> voPage = new Page<>(page, size, result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));
        return voPage;
    }

    private ReportVO convertToVO(Report report) {
        ReportVO vo = new ReportVO();
        BeanUtils.copyProperties(report, vo);
        vo.setTypeText(resolveTypeText(report.getType()));
        vo.setStatusText(resolveStatusText(report.getStatus()));
        if (StringUtils.hasText(report.getImages())) {
            vo.setImages(Arrays.asList(report.getImages().split(",")));
        } else {
            vo.setImages(List.of());
        }

        User reporter = userMapper.selectById(report.getReporterId());
        if (reporter != null) {
            vo.setReporterNickname(reporter.getNickname());
        }
        User reported = userMapper.selectById(report.getReportedId());
        if (reported != null) {
            vo.setReportedNickname(reported.getNickname());
        }
        if (report.getTargetType() != null && report.getTargetType() == TARGET_TYPE_ORDER) {
            Order order = orderMapper.selectById(report.getTargetId());
            if (order != null) {
                vo.setTargetTitle(order.getOrderNo());
            }
        } else if (report.getTargetType() != null && report.getTargetType() == TARGET_TYPE_USER) {
            User target = userMapper.selectById(report.getTargetId());
            if (target != null) {
                vo.setTargetTitle(target.getNickname());
            }
        }
        return vo;
    }

    private String resolveTypeText(Integer type) {
        if (type == null) {
            return "其他";
        }
        return switch (type) {
            case 1 -> "联系方式异常";
            case 2 -> "中介/诱导";
            case 3 -> "服务违规";
            case 4 -> "订单争议";
            default -> "其他";
        };
    }

    private String resolveStatusText(Integer status) {
        if (status == null || status == 0) {
            return "待处理";
        }
        if (status == 1) {
            return "成立";
        }
        if (status == 2) {
            return "不成立";
        }
        return "未知";
    }

    private int normalizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    private int normalizeSize(Integer size, int maxSize) {
        if (size == null || size < 1) {
            return 10;
        }
        return Math.min(size, maxSize);
    }

    private void validateReportStatus(Integer status) {
        if (status != null && status != 0 && status != 1 && status != 2) {
            throw new BizException("申诉状态错误");
        }
    }

    private void validateTargetType(Integer targetType) {
        if (targetType != null && targetType != TARGET_TYPE_ORDER && targetType != TARGET_TYPE_USER) {
            throw new BizException("举报/申诉对象类型错误");
        }
    }
}
