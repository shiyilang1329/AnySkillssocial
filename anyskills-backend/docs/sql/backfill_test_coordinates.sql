-- ============================================================================
-- 测试库专用：为缺失经纬度的需求/服务记录回填默认坐标
-- ----------------------------------------------------------------------------
-- 目的：订单详情页"导航"按钮(viewLocation)依赖订单关联 demand/service 的经纬度。
--       测试数据若经纬度为 NULL，导航只会弹"暂未设置位置信息"；回填后地图可正常调起。
-- 注意：
--   1. 仅用于测试库！生产环境严禁执行（应通过发布流程补全坐标，而非裸改坐标列）。
--   2. 默认坐标取北京天安门(116.397428, 39.90923)，请按实际测试城市修改下方两个常量。
--   3. 已自带预览 SELECT，执行 UPDATE 前请先确认影响行数。
-- ============================================================================

-- 预览：将受影响的需求记录数
SELECT COUNT(*) AS demand_to_fix
FROM demand
WHERE longitude IS NULL OR latitude IS NULL;

-- 预览：将受影响的服务记录数
SELECT COUNT(*) AS service_to_fix
FROM `service`
WHERE longitude IS NULL OR latitude IS NULL;

-- 回填需求坐标（默认：北京天安门）
UPDATE demand
SET longitude = 116.397428,
    latitude  = 39.90923
WHERE longitude IS NULL OR latitude IS NULL;

-- 回填服务坐标（默认：北京天安门）
UPDATE `service`
SET longitude = 116.397428,
    latitude  = 39.90923
WHERE longitude IS NULL OR latitude IS NULL;
