-- ============================================================
-- 律师事务所案件管理系统 - 数据库初始化脚本
-- 使用方法: mysql -uroot -p < sql/lawfirm.sql
-- 默认账号: admin / 123456
-- ============================================================

CREATE DATABASE IF NOT EXISTS lawfirm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lawfirm;

-- ------------------------------------------------------------
-- 系统用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    real_name   VARCHAR(50)  COMMENT '真实姓名',
    role        VARCHAR(20)  DEFAULT 'CLERK' COMMENT '角色: ADMIN管理员/LAWYER律师/CLERK助理',
    phone       VARCHAR(20)  COMMENT '手机号',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='系统用户表';

-- ------------------------------------------------------------
-- 律师表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS lawyer;
CREATE TABLE lawyer (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender      VARCHAR(10)  COMMENT '性别',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    title       VARCHAR(50)  COMMENT '职称',
    specialty   VARCHAR(200) COMMENT '擅长领域',
    status      VARCHAR(20)  DEFAULT '在职' COMMENT '状态: 在职/离职',
    hire_date   DATE         COMMENT '入职日期',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='律师表';

-- ------------------------------------------------------------
-- 客户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS client;
CREATE TABLE client (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender      VARCHAR(10)  COMMENT '性别',
    phone       VARCHAR(20)  COMMENT '手机号',
    email       VARCHAR(100) COMMENT '邮箱',
    id_card     VARCHAR(30)  COMMENT '证件号',
    address     VARCHAR(200) COMMENT '地址',
    source      VARCHAR(50)  COMMENT '客户来源',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='客户表';

-- ------------------------------------------------------------
-- 案件表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS case_info;
CREATE TABLE case_info (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    case_no     VARCHAR(50)  COMMENT '案号',
    case_name   VARCHAR(200) NOT NULL COMMENT '案件名称',
    case_type   VARCHAR(20)  DEFAULT '民事' COMMENT '案件类型: 民事/刑事/行政/经济/其他',
    client_id   BIGINT       COMMENT '客户ID',
    lawyer_id   BIGINT       COMMENT '承办律师ID',
    status      VARCHAR(20)  DEFAULT '待立案' COMMENT '状态: 待立案/已立案/审理中/已结案/已归档',
    description TEXT         COMMENT '案件描述',
    court       VARCHAR(100) COMMENT '受理法院',
    open_date   DATE         COMMENT '立案日期',
    close_date  DATE         COMMENT '结案日期',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_client (client_id),
    KEY idx_lawyer (lawyer_id),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='案件表';

-- ------------------------------------------------------------
-- 案件文档表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS case_document;
CREATE TABLE case_document (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    case_id     BIGINT       NOT NULL COMMENT '案件ID',
    file_name   VARCHAR(255) COMMENT '原文件名',
    file_url    VARCHAR(255) COMMENT '存储文件名',
    file_size   BIGINT       COMMENT '文件大小(字节)',
    uploader_id BIGINT       COMMENT '上传人ID',
    upload_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    remark      VARCHAR(500) COMMENT '备注',
    KEY idx_case (case_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='案件文档表';

-- ------------------------------------------------------------
-- 任务/日程表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS case_task;
CREATE TABLE case_task (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    case_id     BIGINT       COMMENT '案件ID(可为空=通用待办)',
    title       VARCHAR(200) NOT NULL COMMENT '任务标题',
    content     TEXT         COMMENT '任务内容',
    task_date   DATE         COMMENT '任务日期',
    status      VARCHAR(20)  DEFAULT '待办' COMMENT '状态: 待办/已完成',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_case (case_id),
    KEY idx_date (task_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='任务日程表';

-- ------------------------------------------------------------
-- 费用表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS case_fee;
CREATE TABLE case_fee (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    case_id     BIGINT       NOT NULL COMMENT '案件ID',
    fee_name    VARCHAR(100) COMMENT '费用名称',
    fee_type    VARCHAR(10)  DEFAULT '收入' COMMENT '类型: 收入/支出',
    amount      DECIMAL(12,2) COMMENT '金额(元)',
    pay_date    DATE         COMMENT '发生日期',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_case (case_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='费用表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 用户 (密码均为 123456, BCrypt 加密)
INSERT INTO sys_user (username, password, real_name, role, phone) VALUES
('admin',    '$2a$10$20Qh2evvy0xnlPc72CgCFuLZZVhUKm16pq4z1WLZDzzUd7vUY1fv.', '系统管理员', 'ADMIN',  '13800000000'),
('lawyer01', '$2a$10$20Qh2evvy0xnlPc72CgCFuLZZVhUKm16pq4z1WLZDzzUd7vUY1fv.', '张伟',      'LAWYER', '13800000001'),
('clerk01',  '$2a$10$20Qh2evvy0xnlPc72CgCFuLZZVhUKm16pq4z1WLZDzzUd7vUY1fv.', '刘助理',    'CLERK',   '13800000002');

-- 律师
INSERT INTO lawyer (name, gender, phone, email, title, specialty, status, hire_date) VALUES
('张伟', '男', '13900000001', 'zhangwei@lawfirm.com', '高级合伙人', '公司法、合同法',          '在职', '2018-03-01'),
('李娜', '女', '13900000002', 'lina@lawfirm.com',     '合伙人',     '刑事辩护',              '在职', '2019-06-15'),
('王强', '男', '13900000003', 'wangqiang@lawfirm.com','执业律师',   '婚姻家庭、继承',        '在职', '2021-09-01'),
('刘敏', '女', '13900000004', 'liumin@lawfirm.com',   '执业律师',   '劳动争议、交通事故',    '在职', '2022-02-20');

-- 客户
INSERT INTO client (name, gender, phone, email, id_card, address, source, remark) VALUES
('陈建国', '男', '13700000001', 'chenjg@163.com', '342401198501011234', '安徽省合肥市蜀山区', '朋友介绍', ''),
('赵秀英', '女', '13700000002', 'zhaoxy@qq.com', '342401199002022345', '安徽省合肥市包河区', '网络搜索', ''),
('孙志远', '男', '13700000003', 'sunzy@163.com', '342401197812033456', '安徽省芜湖市镜湖区', '老客户',   '合作多年'),
('周丽丽', '女', '13700000004', 'zhoull@qq.com', '342401199505044567', '安徽省合肥市庐阳区', '朋友介绍', '');

-- 案件
INSERT INTO case_info (case_no, case_name, case_type, client_id, lawyer_id, status, description, court, open_date, close_date) VALUES
('案202608010001', '陈建国诉华宇公司合同纠纷案',        '民事', 1, 1, '审理中', '货款拖欠纠纷，标的额 56 万元',         '合肥市蜀山区人民法院',           '2026-08-01', NULL),
('案202607150002', '赵秀英涉嫌诈骗罪一案',              '刑事', 2, 2, '已立案', '侦查阶段介入，提供法律帮助',           '合肥市公安局包河分局',           '2026-07-15', NULL),
('案202606200003', '孙志远房屋继承纠纷案',              '民事', 3, 3, '已结案', '遗产分配争议，已达成调解协议',         '合肥市庐阳区人民法院',           '2026-06-20', '2026-07-28'),
('案202605100004', '周丽丽劳动争议仲裁案',              '民事', 4, 4, '审理中', '公司违法解除劳动合同，主张赔偿金',     '合肥市劳动人事争议仲裁委员会',   '2026-05-10', NULL),
('案202604020005', '陈建国交通事故责任纠纷案',          '民事', 1, 4, '待立案', '材料收集中，待补充伤残鉴定报告',       '合肥市包河区人民法院',           NULL, NULL);

-- 任务
INSERT INTO case_task (case_id, title, content, task_date, status) VALUES
(1, '提交补充证据', '整理双方往来邮件与银行转账记录',       '2026-08-05', '待办'),
(2, '会见当事人',   '前往看守所会见赵秀英',                 '2026-08-06', '待办'),
(3, '归档结案材料', '整理调解书、送达回证等归档',           '2026-08-10', '待办'),
(4, '准备开庭提纲', '劳动仲裁开庭日为 8 月 12 日',          '2026-08-12', '待办'),
(5, '联系鉴定机构', '确认伤残鉴定报告出具时间',             '2026-08-07', '待办');

-- 费用
INSERT INTO case_fee (case_id, fee_name, fee_type, amount, pay_date, remark) VALUES
(1, '代理费（首期）', '收入', 30000.00, '2026-08-01', '委托代理合同约定'),
(1, '鉴定费垫付',     '支出', 3000.00,  '2026-08-03', '垫付笔迹鉴定费用'),
(2, '律师费',         '收入', 50000.00, '2026-07-16', '刑事辩护阶段收费'),
(3, '代理费',         '收入', 20000.00, '2026-06-21', ''),
(3, '差旅费',         '支出', 1200.00,  '2026-06-28', '赴外地法院调查取证'),
(4, '代理费（首期）', '收入', 15000.00, '2026-05-11', '');
