-- ============================================
-- 表: lost_item (失物登记表)
-- 用途: 记录失主上报的丢失物品信息，用于匹配拾得物
-- ============================================
CREATE TABLE IF NOT EXISTS lost_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL COMMENT '失主姓名',
  phone VARCHAR(20) NOT NULL COMMENT '失主手机号',
  lost_name VARCHAR(100) NOT NULL COMMENT '失物名称',
  lost_date_time VARCHAR(100) COMMENT '丢失时间',
  lost_location VARCHAR(200) COMMENT '丢失地点',
  lost_description TEXT COMMENT '失物特征',
  status INT DEFAULT 0 COMMENT '状态：0-登记，1-已找到，2-已归还' ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='失物登记表';
  
-- ============================================
-- 表: found_item (招领登记表)
-- 用途: 记录拾得人上报的拾得物品信息，用于寻找失主
-- ============================================
CREATE TABLE IF NOT EXISTS found_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  finder_name VARCHAR(50) NOT NULL COMMENT '拾得人姓名',
  finder_phone VARCHAR(20) NOT NULL COMMENT '拾得人手机号',
  found_name VARCHAR(100) NOT NULL COMMENT '拾得物品名称',
  found_date_time VARCHAR(100) COMMENT '拾得时间',
  found_location VARCHAR(200) COMMENT '拾得地点',
  found_description TEXT COMMENT '物品特征',
  status INT DEFAULT 0 COMMENT '状态：0-登记，1-已匹配，2-已归还' ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招领登记表';

-- ============================================
-- 表: chat_his_msg (对话历史表)
-- 用途: 存储用户与 AI 助手的聊天记录，用于上下文理解
-- ============================================
CREATE TABLE `chat_his_msg`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '流水号,自动增长方式'
,
  `chat_id` varchar(64) NOT NULL COMMENT '用户会话id',
  `message` varchar(6000) NOT NULL COMMENT '消息',
  `type_role` varchar(10) NOT NULL COMMENT 'USER:用户消息；AI：LLM 返回消息',
  `model` varchar(100) DEFAULT NULL COMMENT '生成该消息所使用的模型标签（对应前端 ModelOption.label），仅 USER 消息有效',
PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB  DEFAULT CHARSET=utf8mb4 COMMENT='对话历史表';

-- ============================================
-- 迁移语句（针对已存在的旧表，新增 model 列）
-- 执行前请备份数据库；执行后旧记录 model 列为 NULL，前端将 fallback 到当前选中模型
-- ============================================
-- ALTER TABLE `chat_his_msg` ADD COLUMN `model` varchar(100) DEFAULT NULL COMMENT '生成该消息所使用的模型标签（对应前端 ModelOption.label），仅 USER 消息有效' AFTER `type_role`;