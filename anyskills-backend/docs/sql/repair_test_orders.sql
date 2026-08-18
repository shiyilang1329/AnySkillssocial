-- ============================================================================
-- 测试库卡单状态修复脚本（仅用于测试环境，切勿用于生产）
-- ----------------------------------------------------------------------------
-- 背景：本会话为履约闭环新增了两个定时任务
--   autoCancelPendingOrders()    : status=0 待打卡超时 -> 取消退款(4)
--   autoCompleteServicingOrders(): status=1 服务中超时 -> 推进待确认(2)
--   以及既有 autoConfirmTimeoutOrders(): status=2 待确认超时 -> 自动结算(3)
-- 这三个任务在部署后会以「NOW()-72h」为阈值自动自愈库内卡单（含正确的
-- 资金解冻/结算）。本脚本提供一份「等效果、可立即执行」的 SQL，便于测试库
-- 在部署前/不部署时即刻干净。
--
-- ⚠️ 重要：本脚本只修正 order_info.status，不处理 account 资金表
--          （解冻需求方冻结 / 结算服务方收入）。
--    - 生产环境：务必走后端定时任务或接口，保证账实一致。
--    - 测试环境：资金可重新造数或手动重置，仅置状态即可让流程跑通。
-- ============================================================================

-- 0) 先预览将受影响的卡单（建议先执行，确认范围再更新）
SELECT id, order_no, status, demander_id, provider_id, amount,
       create_time, update_time
FROM order_info
WHERE status IN (0, 1, 2)
ORDER BY status, update_time;

-- 1) status=0 待打卡（超时未开始服务）-> 自动取消(4)
--    正常逻辑应解冻需求方冻结金额；测试库仅置状态。
UPDATE order_info
SET status = 4, update_time = NOW()
WHERE status = 0
  AND update_time <= DATE_SUB(NOW(), INTERVAL 72 HOUR);

-- 2) status=1 服务中（超时未完成双方结束打卡）-> 推进待确认(2)
--    进入服务中需双方现场开始打卡(500m 围栏已生效)，服务大概率发生，故推进；
--    后继由确认超时或手动确认收口。
UPDATE order_info
SET status = 2, update_time = NOW()
WHERE status = 1
  AND update_time <= DATE_SUB(NOW(), INTERVAL 72 HOUR);

-- 3) status=2 待确认（超时未确认完成）-> 自动完成(3)
--    正常逻辑应解冻+结算+入账；测试库仅置状态。
UPDATE order_info
SET status = 3, update_time = NOW()
WHERE status = 2
  AND update_time <= DATE_SUB(NOW(), INTERVAL 72 HOUR);

-- 4) 复核：确认不再有非终态卡单
SELECT status, COUNT(*) AS cnt
FROM order_info
WHERE status IN (0, 1, 2, 3, 4, 5)
GROUP BY status;
