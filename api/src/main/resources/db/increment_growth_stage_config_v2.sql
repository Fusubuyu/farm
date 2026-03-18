-- ============================================
-- 生长阶段配置表升级脚本
-- 版本: V2
-- 说明: 
--   1. 新增 min_weight、max_weight 字段用于自动判断生长阶段
--   2. 将 weight_threshold 重命名为 alert_threshold 用于体重异常告警
-- ============================================

-- 1. 新增体重范围字段
ALTER TABLE growth_stage_config 
ADD COLUMN min_weight DOUBLE DEFAULT 0 COMMENT '体重范围下限(公斤)' AFTER stage_name,
ADD COLUMN max_weight DOUBLE DEFAULT 100 COMMENT '体重范围上限(公斤)' AFTER min_weight;

-- 2. 将 weight_threshold 重命名为 alert_threshold
ALTER TABLE growth_stage_config 
CHANGE COLUMN weight_threshold alert_threshold DOUBLE DEFAULT 10 COMMENT '体重告警阈值(公斤)';

-- 3. 更新默认数据的体重范围（根据实际业务调整）
-- 幼羊期: 0-20公斤
UPDATE growth_stage_config SET min_weight = 0, max_weight = 20 WHERE stage_code = 1;
-- 生长期: 20-40公斤
UPDATE growth_stage_config SET min_weight = 20, max_weight = 40 WHERE stage_code = 2;
-- 育肥期: 40公斤以上
UPDATE growth_stage_config SET min_weight = 40, max_weight = 200 WHERE stage_code = 3;
