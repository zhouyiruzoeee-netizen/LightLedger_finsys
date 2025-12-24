/*
Navicat MySQL Data Transfer

Source Server         : localhost
Source Server Version : 80042
Source Host           : localhost:3306
Source Database       : fin_sys

Target Server Type    : MYSQL
Target Server Version : 80042
File Encoding         : 65001

Date: 2025-12-24 20:47:24
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for accounts
-- ----------------------------
DROP TABLE IF EXISTS `accounts`;
CREATE TABLE `accounts` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '科目ID',
  `code` varchar(50) NOT NULL COMMENT '科目编码',
  `name` varchar(200) NOT NULL COMMENT '科目名称',
  `type` varchar(50) NOT NULL COMMENT '科目类型: asset/liability/equity/income/expense',
  `parent_id` bigint DEFAULT NULL COMMENT '上级科目ID',
  `level` int DEFAULT '1' COMMENT '科目层级',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `balance` decimal(18,2) DEFAULT '0.00' COMMENT '当前余额',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=68 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会计科目表';

-- ----------------------------
-- Records of accounts
-- ----------------------------
INSERT INTO `accounts` VALUES ('1', '1000', '资产', 'asset', null, '1', 'CNY', '5280450.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('2', '1001', '流动资产', 'asset', '1', '2', 'CNY', '3256780.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('3', '100101', '现金', 'asset', '2', '3', 'CNY', '50000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('4', '100102', '银行存款', 'asset', '2', '3', 'CNY', '2156780.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('5', '100103', '应收账款', 'asset', '2', '3', 'CNY', '523840.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('6', '100104', '预付账款', 'asset', '2', '3', 'CNY', '280160.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('7', '100105', '存货', 'asset', '2', '3', 'CNY', '246000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('8', '1002', '固定资产', 'asset', '1', '2', 'CNY', '2023670.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('9', '100201', '房屋建筑物', 'asset', '8', '3', 'CNY', '1500000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('10', '100202', '机器设备', 'asset', '8', '3', 'CNY', '380000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('11', '100203', '办公设备', 'asset', '8', '3', 'CNY', '143670.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('12', '2000', '负债', 'liability', null, '1', 'CNY', '1856320.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('13', '2001', '流动负债', 'liability', '12', '2', 'CNY', '1456320.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('14', '200101', '应付账款', 'liability', '13', '3', 'CNY', '392150.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('15', '200102', '预收账款', 'liability', '13', '3', 'CNY', '180000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('16', '200103', '应付职工薪酬', 'liability', '13', '3', 'CNY', '285600.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('17', '200104', '应交税费', 'liability', '13', '3', 'CNY', '598570.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('18', '2002', '长期负债', 'liability', '12', '2', 'CNY', '400000.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('19', '200201', '长期借款', 'liability', '18', '3', 'CNY', '400000.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('20', '3000', '所有者权益', 'equity', null, '1', 'CNY', '3424130.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('21', '3001', '实收资本', 'equity', '20', '2', 'CNY', '3000000.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('22', '3002', '资本公积', 'equity', '20', '2', 'CNY', '107220.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('23', '3003', '盈余公积', 'equity', '20', '2', 'CNY', '0.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('24', '3004', '未分配利润', 'equity', '20', '2', 'CNY', '316910.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('25', '4000', '收入', 'income', null, '1', 'CNY', '1245680.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('26', '4001', '主营业务收入', 'income', '25', '2', 'CNY', '1180000.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('27', '4002', '其他业务收入', 'income', '25', '2', 'CNY', '65680.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('28', '5000', '费用', 'expense', null, '1', 'CNY', '928770.00', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `accounts` VALUES ('29', '5001', '主营业务成本', 'expense', '28', '2', 'CNY', '742350.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('30', '5002', '销售费用', 'expense', '28', '2', 'CNY', '86240.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('31', '5003', '管理费用', 'expense', '28', '2', 'CNY', '78680.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);
INSERT INTO `accounts` VALUES ('32', '5004', '财务费用', 'expense', '28', '2', 'CNY', '21500.00', 'active', '2025-12-20 13:10:06', 'system', '2025-12-24 03:16:11', null);

-- ----------------------------
-- Table structure for account_reconciliations
-- ----------------------------
DROP TABLE IF EXISTS `account_reconciliations`;
CREATE TABLE `account_reconciliations` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '对账ID',
  `account_id` bigint NOT NULL COMMENT '科目ID',
  `reconcile_date` date NOT NULL COMMENT '对账日期',
  `beginning_balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '期初余额（上一次对账的期末余额）',
  `ending_balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '期末余额（用户输入的）',
  `calculated_balance` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '计算余额（期初余额+已选交易发生额）',
  `difference` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '差额',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/confirmed',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_account_id` (`account_id`),
  KEY `idx_reconcile_date` (`reconcile_date`),
  KEY `idx_account_date` (`account_id`,`reconcile_date`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='对账记录表';

-- ----------------------------
-- Records of account_reconciliations
-- ----------------------------
INSERT INTO `account_reconciliations` VALUES ('1', '5', '2025-12-23', '0.00', '0.00', '0.00', '0.00', 'confirmed', '2025-12-24 00:39:20', 'admin', null, null);
INSERT INTO `account_reconciliations` VALUES ('2', '4', '2025-12-23', '0.00', '0.00', '0.00', '0.00', 'confirmed', '2025-12-24 04:32:49', 'admin', null, null);

-- ----------------------------
-- Table structure for audit_log
-- ----------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `action` varchar(100) NOT NULL COMMENT '操作类型',
  `module` varchar(100) DEFAULT NULL COMMENT '模块',
  `entity_type` varchar(100) DEFAULT NULL COMMENT '实体类型',
  `entity_id` bigint DEFAULT NULL COMMENT '实体ID',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_action` (`action`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';

-- ----------------------------
-- Records of audit_log
-- ----------------------------

-- ----------------------------
-- Table structure for bills
-- ----------------------------
DROP TABLE IF EXISTS `bills`;
CREATE TABLE `bills` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '账单ID',
  `bill_no` varchar(100) NOT NULL COMMENT '账单号',
  `vendor_id` bigint NOT NULL COMMENT '供应商ID',
  `due_date` date NOT NULL COMMENT '到期日期',
  `total_amount` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '总金额',
  `paid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '已付金额',
  `unpaid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '待付款金额',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/pending/partial/paid/overdue',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bill_no` (`bill_no`),
  KEY `idx_vendor_id` (`vendor_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='应付账单表';

-- ----------------------------
-- Records of bills
-- ----------------------------
INSERT INTO `bills` VALUES ('1', 'BILL-001', '51042', '2025-12-18', '110619.47', '0.00', '110619.47', 'overdue', '2025-12-23 22:53:55', 'system', '2025-12-24 05:33:17', null);
INSERT INTO `bills` VALUES ('2', 'BILL-002', '51042', '2025-11-20', '75221.24', '50000.00', '25221.24', 'partial', '2025-12-23 22:53:55', 'system', '2025-12-24 05:33:17', null);
INSERT INTO `bills` VALUES ('3', 'BILL-003', '51042', '2026-01-10', '7522.12', '0.00', '7522.12', 'pending', '2025-12-23 22:53:55', 'system', '2025-12-24 05:33:17', null);
INSERT INTO `bills` VALUES ('4', 'BILL-004', '51042', '2026-01-25', '40353.98', '0.00', '40353.98', 'pending', '2025-12-23 22:53:55', 'system', '2025-12-24 05:33:17', null);
INSERT INTO `bills` VALUES ('5', 'BILL-20134669', '50032', '2026-01-22', '500.00', '0.00', '500.00', 'pending', '2025-12-24 04:02:54', 'admin', '2025-12-24 06:24:46', 'admin');

-- ----------------------------
-- Table structure for bill_line_items
-- ----------------------------
DROP TABLE IF EXISTS `bill_line_items`;
CREATE TABLE `bill_line_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `bill_id` bigint NOT NULL COMMENT '账单ID',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `quantity` decimal(10,2) DEFAULT '1.00' COMMENT '数量',
  `unit_price` decimal(18,2) DEFAULT '0.00' COMMENT '单价',
  `amount` decimal(18,2) NOT NULL COMMENT '金额',
  `account_code` varchar(50) DEFAULT NULL COMMENT '费用科目编码',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_bill_id` (`bill_id`),
  KEY `idx_account_code` (`account_code`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账单明细表';

-- ----------------------------
-- Records of bill_line_items
-- ----------------------------
INSERT INTO `bill_line_items` VALUES ('1', '1', '服务器设备', '2.00', '50000.00', '100000.00', '5001', '2025-12-23 22:53:55');
INSERT INTO `bill_line_items` VALUES ('2', '1', '网络设备', '1.00', '10619.47', '10619.47', '5001', '2025-12-23 22:53:55');
INSERT INTO `bill_line_items` VALUES ('3', '2', '办公家具', '10.00', '7522.12', '75221.24', '5001', '2025-12-23 22:53:55');
INSERT INTO `bill_line_items` VALUES ('4', '3', '办公用品', '50.00', '150.44', '7522.12', '5001', '2025-12-23 22:53:55');
INSERT INTO `bill_line_items` VALUES ('5', '4', '物流服务', '1.00', '40353.98', '40353.98', '5001', '2025-12-23 22:53:55');
INSERT INTO `bill_line_items` VALUES ('10', '5', '买一百支笔', '100.00', '5.00', '500.00', '5003', '2025-12-24 05:08:29');

-- ----------------------------
-- Table structure for company_info
-- ----------------------------
DROP TABLE IF EXISTS `company_info`;
CREATE TABLE `company_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(200) NOT NULL COMMENT '企业名称',
  `tax_id` varchar(100) DEFAULT NULL COMMENT '统一社会信用代码',
  `scale` varchar(50) DEFAULT NULL COMMENT '企业规模',
  `registered_capital` decimal(18,2) DEFAULT NULL COMMENT '注册资金（万元）',
  `legal_person` varchar(100) DEFAULT NULL COMMENT '法定代表人',
  `contact_phone` varchar(50) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(500) DEFAULT NULL COMMENT '企业地址',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='企业信息表';

-- ----------------------------
-- Records of company_info
-- ----------------------------
INSERT INTO `company_info` VALUES ('1', '示例企业有限公司', '91110000123456789X', 'small', '300.00', '张三', '010-12345678', '北京市朝阳区xxx路123号', '2025-12-20 13:10:06', null);
INSERT INTO `company_info` VALUES ('2', '示例企业有限公司', '91110000123456789X', 'small', '300.00', '张三', '010-12345678', '北京市朝阳区xxx路123号', '2025-12-23 22:53:55', null);

-- ----------------------------
-- Table structure for customers
-- ----------------------------
DROP TABLE IF EXISTS `customers`;
CREATE TABLE `customers` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '供应商ID',
  `code` varchar(50) NOT NULL COMMENT '供应商编号',
  `name` varchar(200) NOT NULL COMMENT '供应商名称',
  `contact_person` varchar(100) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(50) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  `payment_terms` varchar(100) DEFAULT NULL COMMENT '付款方式',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=51047 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='供应商表';

-- ----------------------------
-- Records of customers
-- ----------------------------
INSERT INTO `customers` VALUES ('50031', 'CUS-001', '华为技术有限公司', '李总', '0755-28780808', 'li@huawei.com', '月结30天', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `customers` VALUES ('50032', 'CUS-002', '腾讯科技有限公司', '张经理', '0755-86013388', 'zhang@tencent.com', '货到付款', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `customers` VALUES ('50033', 'CUS-003', '阿里巴巴集团', '王主管', '0571-85022088', 'wang@alibaba.com', '月结60天', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `customers` VALUES ('50034', 'CUS-004', '百度在线网络技术公司', '赵先生', '010-59928888', 'zhao@baidu.com', '预付30%', 'inactive', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `customers` VALUES ('50035', 'CUS-005', '京东集团', '刘经理', '010-89127000', 'liu@jd.com', '月结45天', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `customers` VALUES ('51036', 'CUST435412', '88', '', '1334567890', '', '', 'active', '2025-12-23 16:27:16', 'admin', null, null);

-- ----------------------------
-- Table structure for expense_claims
-- ----------------------------
DROP TABLE IF EXISTS `expense_claims`;
CREATE TABLE `expense_claims` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报销ID',
  `claim_no` varchar(100) NOT NULL COMMENT '报销单号',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `employee` varchar(100) NOT NULL COMMENT '员工',
  `department` varchar(100) DEFAULT NULL COMMENT '部门',
  `date` date NOT NULL COMMENT '日期',
  `amount` decimal(18,2) NOT NULL COMMENT '金额',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/pending/approved/rejected',
  `approver` varchar(100) DEFAULT NULL COMMENT '审批人',
  `approval_date` datetime DEFAULT NULL COMMENT '审批日期',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_claim_no` (`claim_no`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='费用报销表';

-- ----------------------------
-- Records of expense_claims
-- ----------------------------
INSERT INTO `expense_claims` VALUES ('1', 'EXP-2025-068', '参加行业展会', '李四', '市场部', '2025-12-17', '5680.00', 'pending', null, null, '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `expense_claims` VALUES ('2', 'EXP-2025-067', '客户拜访差旅费', '王五', '销售部', '2025-12-13', '2850.00', 'approved', '财务经理', '2025-12-14 10:30:00', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `expense_claims` VALUES ('3', 'EXP-2025-066', '购买开发工具', '赵六', '技术部', '2025-12-10', '1200.00', 'approved', '财务经理', '2025-12-11 14:20:00', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `expense_claims` VALUES ('4', 'EXP-2025-065', '办公用品采购', '孙七', '行政部', '2025-12-08', '860.00', 'rejected', '财务经理', '2025-12-09 09:15:00', '2025-12-20 13:10:06', 'system', null, null);

-- ----------------------------
-- Table structure for invoices
-- ----------------------------
DROP TABLE IF EXISTS `invoices`;
CREATE TABLE `invoices` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '发票ID',
  `invoice_no` varchar(100) NOT NULL COMMENT '发票号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `invoice_date` date NOT NULL COMMENT '发票日期',
  `due_date` date NOT NULL COMMENT '到期日期',
  `total_amount` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '总金额',
  `paid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '已收金额',
  `unpaid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '待收款金额',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/pending/partial/paid/overdue',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_no` (`invoice_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_invoices_customer` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='应收发票表';

-- ----------------------------
-- Records of invoices
-- ----------------------------
INSERT INTO `invoices` VALUES ('1', 'INV-1766509606525', '50032', '2025-12-24', '2026-01-22', '7999.00', '0.00', '7999.00', 'pending', '2025-12-24 01:06:47', 'admin', '2025-12-24 04:30:23', 'admin');
INSERT INTO `invoices` VALUES ('2', 'INV-1766533491035', '50035', '2025-12-24', '2026-01-22', '6999.00', '0.00', '6999.00', 'pending', '2025-12-24 07:44:51', 'admin', '2025-12-24 07:44:57', 'admin');

-- ----------------------------
-- Table structure for invoices_new
-- ----------------------------
DROP TABLE IF EXISTS `invoices_new`;
CREATE TABLE `invoices_new` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '发票ID',
  `invoice_no` varchar(100) NOT NULL COMMENT '发票号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `invoice_date` date NOT NULL COMMENT '发票日期',
  `due_date` date NOT NULL COMMENT '到期日期',
  `total_amount` decimal(18,2) NOT NULL DEFAULT '0.00' COMMENT '总金额',
  `paid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '已收金额',
  `unpaid_amount` decimal(18,2) DEFAULT '0.00' COMMENT '待收款金额',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/pending/partial/paid/overdue',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_invoice_no` (`invoice_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='应收发票表';

-- ----------------------------
-- Records of invoices_new
-- ----------------------------

-- ----------------------------
-- Table structure for invoice_line_items
-- ----------------------------
DROP TABLE IF EXISTS `invoice_line_items`;
CREATE TABLE `invoice_line_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `invoice_id` bigint NOT NULL COMMENT '发票ID',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `quantity` decimal(10,2) DEFAULT '1.00' COMMENT '数量',
  `unit_price` decimal(18,2) DEFAULT '0.00' COMMENT '单价',
  `amount` decimal(18,2) NOT NULL COMMENT '金额',
  `account_code` varchar(50) DEFAULT NULL COMMENT '收入科目编码',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`),
  KEY `idx_account_code` (`account_code`),
  CONSTRAINT `fk_invoice_line_items_invoice` FOREIGN KEY (`invoice_id`) REFERENCES `invoices` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='发票明细表';

-- ----------------------------
-- Records of invoice_line_items
-- ----------------------------
INSERT INTO `invoice_line_items` VALUES ('3', '1', '卖出一台电脑', '1.00', '7999.00', '7999.00', '4001', '2025-12-24 04:13:30');
INSERT INTO `invoice_line_items` VALUES ('4', '2', '机器', '1.00', '6999.00', '6999.00', '4001', '2025-12-24 07:44:51');

-- ----------------------------
-- Table structure for payments
-- ----------------------------
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '付款ID',
  `invoice_id` bigint NOT NULL COMMENT '账单ID',
  `payment_date` date NOT NULL COMMENT '付款日期',
  `payment_method` varchar(50) DEFAULT 'bank_transfer' COMMENT '付款方式: bank_transfer/cash/check',
  `account_id` bigint DEFAULT NULL COMMENT '付款账户ID',
  `amount` decimal(18,2) NOT NULL COMMENT '付款金额',
  `status` varchar(20) DEFAULT 'completed' COMMENT '状态: completed/pending/cancelled',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_invoice_id` (`invoice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='付款表';

-- ----------------------------
-- Records of payments
-- ----------------------------

-- ----------------------------
-- Table structure for reconciliation_transactions
-- ----------------------------
DROP TABLE IF EXISTS `reconciliation_transactions`;
CREATE TABLE `reconciliation_transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `reconciliation_id` bigint NOT NULL COMMENT '对账ID',
  `transaction_id` bigint NOT NULL COMMENT '交易ID',
  `split_id` bigint NOT NULL COMMENT '分录明细ID',
  `selected` tinyint(1) DEFAULT '0' COMMENT '是否选中',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_reconciliation_id` (`reconciliation_id`),
  KEY `idx_transaction_id` (`transaction_id`),
  KEY `idx_split_id` (`split_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='对账交易明细表';

-- ----------------------------
-- Records of reconciliation_transactions
-- ----------------------------

-- ----------------------------
-- Table structure for reports
-- ----------------------------
DROP TABLE IF EXISTS `reports`;
CREATE TABLE `reports` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '报表ID',
  `name` varchar(200) NOT NULL COMMENT '报表名称',
  `type` varchar(100) NOT NULL COMMENT '报表类型',
  `creator` varchar(100) DEFAULT NULL COMMENT '生成人',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '生成时间',
  `format` varchar(20) DEFAULT 'PDF' COMMENT '格式: PDF/Excel',
  `file_path` varchar(500) DEFAULT NULL COMMENT '文件路径',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='报表表';

-- ----------------------------
-- Records of reports
-- ----------------------------
INSERT INTO `reports` VALUES ('1', '资产负债表_2025年11月', '资产负债表', '张会计', '2025-12-01 14:30:00', 'PDF', null, '2025-12-20 13:10:06', null);
INSERT INTO `reports` VALUES ('2', '利润表_2025年第三季度', '利润表', '李经理', '2025-10-15 10:20:00', 'Excel', null, '2025-12-20 13:10:06', null);
INSERT INTO `reports` VALUES ('3', '现金流量表_2025年10月', '现金流量表', '张会计', '2025-11-05 16:45:00', 'PDF', null, '2025-12-20 13:10:06', null);
INSERT INTO `reports` VALUES ('4', '资产负债表_2025年11月', '资产负债表', '张会计', '2025-12-01 14:30:00', 'PDF', null, '2025-12-23 22:53:55', null);
INSERT INTO `reports` VALUES ('5', '利润表_2025年第三季度', '利润表', '李经理', '2025-10-15 10:20:00', 'Excel', null, '2025-12-23 22:53:55', null);
INSERT INTO `reports` VALUES ('6', '现金流量表_2025年10月', '现金流量表', '张会计', '2025-11-05 16:45:00', 'PDF', null, '2025-12-23 22:53:55', null);

-- ----------------------------
-- Table structure for splits
-- ----------------------------
DROP TABLE IF EXISTS `splits`;
CREATE TABLE `splits` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分录明细ID',
  `transaction_id` bigint NOT NULL COMMENT '交易ID',
  `account_id` bigint NOT NULL COMMENT '科目ID',
  `description` varchar(500) DEFAULT NULL COMMENT '摘要',
  `amount` decimal(18,2) NOT NULL COMMENT '金额（正数为借方，负数为贷方）',
  `debit` decimal(18,2) DEFAULT '0.00' COMMENT '借方金额',
  `credit` decimal(18,2) DEFAULT '0.00' COMMENT '贷方金额',
  `tax_rate` decimal(5,2) DEFAULT '0.00' COMMENT '税率',
  `department` varchar(100) DEFAULT NULL COMMENT '部门',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`),
  KEY `idx_transaction_id` (`transaction_id`),
  KEY `idx_account_id` (`account_id`)
) ENGINE=InnoDB AUTO_INCREMENT=51 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分录明细表（借贷分录）';

-- ----------------------------
-- Records of splits
-- ----------------------------
INSERT INTO `splits` VALUES ('1', '1', '31', '办公用品采购', '3250.00', '3250.00', '0.00', '0.00', '行政部', '2025-12-20 13:10:06', 'system');
INSERT INTO `splits` VALUES ('2', '1', '4', '办公用品采购', '-3250.00', '0.00', '3250.00', '0.00', '行政部', '2025-12-20 13:10:06', 'system');
INSERT INTO `splits` VALUES ('7', '1', '31', '办公用品采购', '3250.00', '3250.00', '0.00', '0.00', '行政部', '2025-12-23 22:53:55', 'system');
INSERT INTO `splits` VALUES ('8', '1', '4', '办公用品采购', '-3250.00', '0.00', '3250.00', '0.00', '行政部', '2025-12-23 22:53:55', 'system');
INSERT INTO `splits` VALUES ('17', '11', '4', '收入转账 - 银行存款', '7999.00', '7999.00', '0.00', '0.00', '', '2025-12-24 01:48:52', 'admin');
INSERT INTO `splits` VALUES ('18', '11', '26', '收入 - 主营业务收入', '-7999.00', '0.00', '7999.00', '0.00', '', '2025-12-24 01:48:52', 'admin');
INSERT INTO `splits` VALUES ('21', '13', '4', '收款 - 银行存款', '7999.00', '7999.00', '0.00', '0.00', null, '2025-12-24 01:59:29', 'admin');
INSERT INTO `splits` VALUES ('22', '13', '26', '主营业务收入', '-7999.00', '0.00', '7999.00', '0.00', null, '2025-12-24 01:59:29', 'admin');
INSERT INTO `splits` VALUES ('25', '12', '4', '收入转账 - 银行存款', '7999.00', '7999.00', '0.00', '0.00', '', '2025-12-24 02:09:38', 'admin');
INSERT INTO `splits` VALUES ('26', '12', '26', '收入 - 主营业务收入', '-7999.00', '0.00', '7999.00', '0.00', '', '2025-12-24 02:09:38', 'admin');
INSERT INTO `splits` VALUES ('27', '14', '4', '收到客户款项', '10000.00', '10000.00', '0.00', '0.00', null, '2025-12-24 02:49:00', 'system');
INSERT INTO `splits` VALUES ('28', '14', '26', '销售收入', '-10000.00', '0.00', '10000.00', '0.00', null, '2025-12-24 02:49:00', 'system');
INSERT INTO `splits` VALUES ('29', '15', '4', '收到客户款项', '50000.00', '50000.00', '0.00', '0.00', null, '2025-12-24 02:54:33', 'system');
INSERT INTO `splits` VALUES ('30', '15', '26', '销售商品收入', '-50000.00', '0.00', '50000.00', '0.00', null, '2025-12-24 02:54:33', 'system');
INSERT INTO `splits` VALUES ('31', '16', '31', '管理费用', '500.00', '500.00', '0.00', '0.00', null, '2025-12-24 04:11:37', 'admin');
INSERT INTO `splits` VALUES ('32', '16', '3', '付款 - 现金', '-500.00', '0.00', '500.00', '0.00', null, '2025-12-24 04:11:37', 'admin');
INSERT INTO `splits` VALUES ('33', '17', '31', '管理费用', '500.00', '500.00', '0.00', '0.00', null, '2025-12-24 04:56:29', 'admin');
INSERT INTO `splits` VALUES ('34', '17', '4', '付款 - 银行存款', '-500.00', '0.00', '500.00', '0.00', null, '2025-12-24 04:56:29', 'admin');
INSERT INTO `splits` VALUES ('41', '18', '29', '主营业务成本', '100.00', '100.00', '0.00', '0.00', '', '2025-12-24 07:00:59', 'admin');
INSERT INTO `splits` VALUES ('42', '18', '6', '付款 - 预付账款', '-100.00', '0.00', '100.00', '0.00', '', '2025-12-24 07:00:59', 'admin');
INSERT INTO `splits` VALUES ('43', '2', '4', '客户付款-华为科技', '1250.00', '1250.00', '0.00', '0.00', '', '2025-12-24 07:01:10', 'admin');
INSERT INTO `splits` VALUES ('44', '2', '5', '客户付款-华为科技', '-1250.00', '0.00', '1250.00', '0.00', '', '2025-12-24 07:01:10', 'admin');
INSERT INTO `splits` VALUES ('45', '3', '30', '员工差旅报销', '850.00', '850.00', '0.00', '0.00', '', '2025-12-24 07:04:01', 'admin');
INSERT INTO `splits` VALUES ('46', '3', '4', '员工差旅报销', '-850.00', '0.00', '850.00', '0.00', '', '2025-12-24 07:04:01', 'admin');
INSERT INTO `splits` VALUES ('47', '19', '31', '管理费用', '500.00', '500.00', '0.00', '0.00', null, '2025-12-24 07:26:26', 'admin');
INSERT INTO `splits` VALUES ('48', '19', '15', '付款 - 预收账款', '-500.00', '0.00', '500.00', '0.00', null, '2025-12-24 07:26:26', 'admin');
INSERT INTO `splits` VALUES ('49', '20', '5', '收款 - 应收账款', '6999.00', '6999.00', '0.00', '0.00', null, '2025-12-24 07:45:19', 'admin');
INSERT INTO `splits` VALUES ('50', '20', '26', '主营业务收入', '-6999.00', '0.00', '6999.00', '0.00', null, '2025-12-24 07:45:19', 'admin');

-- ----------------------------
-- Table structure for transactions
-- ----------------------------
DROP TABLE IF EXISTS `transactions`;
CREATE TABLE `transactions` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `date` date NOT NULL COMMENT '交易日期',
  `reference` varchar(100) NOT NULL COMMENT '参考号',
  `description` varchar(500) DEFAULT NULL COMMENT '摘要',
  `currency` varchar(10) DEFAULT 'CNY' COMMENT '币种',
  `status` varchar(20) DEFAULT 'draft' COMMENT '状态: draft/pending/posted',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reference` (`reference`),
  KEY `idx_date` (`date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分录表（交易主表）';

-- ----------------------------
-- Records of transactions
-- ----------------------------
INSERT INTO `transactions` VALUES ('1', '2025-12-18', 'JE-2025-1218', '办公用品采购', 'CNY', 'posted', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `transactions` VALUES ('2', '2025-12-17', 'JE-2025-1217', '客户付款-华为科技', 'CNY', 'posted', '2025-12-20 13:10:06', 'system', '2025-12-24 07:01:10', 'admin');
INSERT INTO `transactions` VALUES ('3', '2025-12-17', 'JE-2025-1216', '员工差旅报销', 'CNY', 'posted', '2025-12-20 13:10:06', 'system', '2025-12-24 07:04:01', 'admin');
INSERT INTO `transactions` VALUES ('11', '2025-12-23', 'INVOICE-INV-1766509606525-1766512006314', '收入 - INV-1766509606525', 'CNY', 'draft', '2025-12-24 01:46:47', 'admin', '2025-12-24 01:48:52', 'admin');
INSERT INTO `transactions` VALUES ('12', '2025-12-23', 'INVOICE-INV-1766509606525-1766512209619', '收入 - INV-1766509606525', 'CNY', 'draft', '2025-12-24 01:50:10', 'admin', '2025-12-24 02:09:38', 'admin');
INSERT INTO `transactions` VALUES ('13', '2025-12-23', 'INVOICE-INV-1766509606525-1766512769296', '收入 - INV-1766509606525', 'CNY', 'posted', '2025-12-24 01:59:29', 'admin', null, null);
INSERT INTO `transactions` VALUES ('14', '2025-12-24', 'TEST-001', '测试收入交易', 'CNY', 'posted', '2025-12-24 02:49:00', 'system', null, null);
INSERT INTO `transactions` VALUES ('15', '2025-12-24', 'INCOME-TEST-001', '测试销售收入', 'CNY', 'posted', '2025-12-24 02:54:33', 'system', null, null);
INSERT INTO `transactions` VALUES ('16', '2025-12-23', 'BILL-BILL-20134669-1766520693274', '支出 - BILL-20134669', 'CNY', 'posted', '2025-12-24 04:11:37', 'admin', null, null);
INSERT INTO `transactions` VALUES ('17', '2025-12-23', 'BILL-BILL-20134669-1766523388139', '支出 - BILL-20134669', 'CNY', 'posted', '2025-12-24 04:56:28', 'admin', null, null);
INSERT INTO `transactions` VALUES ('18', '2025-12-23', 'BILL-BILL-001-1766528546711', '支出 - BILL-001', 'CNY', 'posted', '2025-12-24 06:22:27', 'admin', '2025-12-24 07:00:59', 'admin');
INSERT INTO `transactions` VALUES ('19', '2025-12-23', 'BILL-BILL-20134669-1766532386134', '支出 - BILL-20134669', 'CNY', 'posted', '2025-12-24 07:26:26', 'admin', null, null);
INSERT INTO `transactions` VALUES ('20', '2025-12-23', 'INVOICE-INV-1766533491035-1766533518630', '收入 - INV-1766533491035', 'CNY', 'posted', '2025-12-24 07:45:19', 'admin', null, null);

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码（加密）',
  `name` varchar(100) NOT NULL COMMENT '姓名',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `role` varchar(50) DEFAULT 'user' COMMENT '角色',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `last_login` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES ('1', 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '张会计', 'zhang@example.com', 'ACCOUNTANT', 'active', '2025-12-24 14:30:49', '2025-12-20 13:10:06', 'system', '2025-12-21 16:25:28', null);
INSERT INTO `users` VALUES ('2', 'manager', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '李经理', 'li@example.com', 'MANAGER', 'active', null, '2025-12-20 13:10:06', 'system', '2025-12-21 16:25:28', null);
INSERT INTO `users` VALUES ('3', 'sales', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '王销售', 'wang@example.com', 'SALES', 'active', null, '2025-12-20 13:10:06', 'system', '2025-12-21 16:25:28', null);
INSERT INTO `users` VALUES ('4', 'purchase', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', '赵采购', 'zhao@example.com', 'PURCHASE', 'active', null, '2025-12-20 13:10:06', 'system', '2025-12-21 16:25:28', null);
INSERT INTO `users` VALUES ('5', '123', '$2a$10$KinTOk492ErFYjjNNP7sKODFbg59Xovg/PLDAq6XQxwKda6qaRxVO', 'sam', '', 'ACCOUNTANT', 'active', null, '2025-12-23 15:12:52', 'admin', null, null);

-- ----------------------------
-- Table structure for vendors
-- ----------------------------
DROP TABLE IF EXISTS `vendors`;
CREATE TABLE `vendors` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `code` varchar(50) NOT NULL COMMENT '客户编号',
  `name` varchar(200) NOT NULL COMMENT '客户名称',
  `contact_person` varchar(100) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(50) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  `payment_terms` varchar(100) DEFAULT NULL COMMENT '付款条款',
  `status` varchar(20) DEFAULT 'active' COMMENT '状态: active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `created_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `updated_at` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `updated_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=51047 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户表（应收）';

-- ----------------------------
-- Records of vendors
-- ----------------------------
INSERT INTO `vendors` VALUES ('50032', 'SUP-002', '上海办公用品供应商', '李总', '021-87654321', 'li@office.com', '货到付款', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `vendors` VALUES ('50033', 'SUP-003', '深圳物流服务公司', '王主管', '0755-11223344', 'wang@logistics.com', '月结60天', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `vendors` VALUES ('50034', 'SUP-004', '广州设备租赁公司', '陈先生', '020-99887766', 'chen@rental.com', '季度结算', 'inactive', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `vendors` VALUES ('50035', 'SUP-005', '杭州软件服务商', '赵工程师', '0571-55667788', 'zhao@software.com', '预付50%', 'active', '2025-12-20 13:10:06', 'system', null, null);
INSERT INTO `vendors` VALUES ('50036', 'VENDOR488457', '123', '', '12345678900', '', '', 'active', '2025-12-23 15:54:49', 'admin', null, null);
INSERT INTO `vendors` VALUES ('51036', 'VENDOR447862', '99', '', '07482868442', '', '', 'active', '2025-12-23 16:27:28', 'admin', null, null);
INSERT INTO `vendors` VALUES ('51042', 'V001', '北京科技有限公司', '张经理', '13800138000', null, null, 'active', '2025-12-24 05:33:17', 'system', null, null);
