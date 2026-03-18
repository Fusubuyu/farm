-- 牲畜档案系统增量SQL脚本
-- 1. 给牲畜档案表添加生长阶段和体重字段
-- 2. 创建体重记录表

-- 1. 给animals表添加生长阶段和体重字段
ALTER TABLE animals ADD COLUMN growth_stage INT DEFAULT 1 COMMENT '生长阶段;1:幼羊期,2:生长期,3:育肥期';
ALTER TABLE animals ADD COLUMN weight DOUBLE DEFAULT 0 COMMENT '体重(公斤)';

-- 2. 创建体重记录表
CREATE TABLE IF NOT EXISTS weight_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    animals_id BIGINT NOT NULL COMMENT '牲畜ID',
    weight DOUBLE NOT NULL COMMENT '体重(公斤)',
    record_time BIGINT NOT NULL COMMENT '记录时间',
    create_by VARCHAR(64) COMMENT '创建人',
    create_time BIGINT COMMENT '创建时间',
    INDEX idx_animals_id (animals_id),
    INDEX idx_record_time (record_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体重记录表';

-- 3. 插入测试数据
-- 为现有牲畜设置默认生长阶段
UPDATE animals SET growth_stage = 1 WHERE growth_stage IS NULL;

-- 为现有牲畜设置默认体重（如果需要）
-- UPDATE animals SET weight = 20.0 WHERE weight IS NULL OR weight = 0;

-- 生长阶段配置表（包含体重阈值）
-- 说明:
--   1. 包含 min_weight、max_weight 字段用于自动判断生长阶段
--   2. alert_threshold 用于体重异常告警
CREATE TABLE IF NOT EXISTS `growth_stage_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `stage_code` INT NOT NULL COMMENT '阶段代码',
    `stage_name` VARCHAR(50) NOT NULL COMMENT '阶段名称',
    `min_weight` DOUBLE DEFAULT 0 COMMENT '体重范围下限(公斤)',
    `max_weight` DOUBLE DEFAULT 100 COMMENT '体重范围上限(公斤)',
    `alert_threshold` DOUBLE DEFAULT 10 COMMENT '体重告警阈值(公斤)',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` BIGINT DEFAULT NULL COMMENT '创建时间',
    `update_time` BIGINT DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_stage_code` (`stage_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生长阶段配置表';

-- 初始化默认数据
-- 幼羊期: 0-20公斤
-- 生长期: 20-40公斤
-- 育肥期: 40公斤以上
INSERT INTO `growth_stage_config` (`stage_code`, `stage_name`, `min_weight`, `max_weight`, `alert_threshold`, `sort_order`, `create_by`, `create_time`) VALUES
(1, '幼羊期', 0, 20, 5.0, 1, 'admin', UNIX_TIMESTAMP() * 1000),
(2, '生长期', 20, 40, 10.0, 2, 'admin', UNIX_TIMESTAMP() * 1000),
(3, '育肥期', 40, 200, 15.0, 3, 'admin', UNIX_TIMESTAMP() * 1000);

-- 预警记录表（用于存储预警历史）
CREATE TABLE IF NOT EXISTS `weight_alert` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `animals_id` BIGINT NOT NULL COMMENT '牲畜ID',
    `animals_name` VARCHAR(100) DEFAULT NULL COMMENT '牲畜名称',
    `growth_stage` INT DEFAULT NULL COMMENT '生长阶段',
    `previous_weight` DOUBLE DEFAULT NULL COMMENT '上次体重',
    `current_weight` DOUBLE DEFAULT NULL COMMENT '当前体重',
    `weight_change` DOUBLE DEFAULT NULL COMMENT '体重变化',
    `threshold` DOUBLE DEFAULT NULL COMMENT '阈值',
    `alert_time` BIGINT DEFAULT NULL COMMENT '预警时间',
    `is_read` INT DEFAULT 0 COMMENT '是否已读 0未读 1已读',
    `create_time` BIGINT DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_animals_id` (`animals_id`),
    KEY `idx_alert_time` (`alert_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='体重预警记录表';