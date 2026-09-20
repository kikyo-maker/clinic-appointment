-- ============================================================
-- 门诊预约挂号系统 数据库初始化脚本
-- 可重复执行：DROP + CREATE DATABASE
-- 字符集 utf8mb4，引擎 InnoDB
-- ============================================================
DROP DATABASE IF EXISTS clinic_appointment;
CREATE DATABASE clinic_appointment CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE clinic_appointment;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
CREATE TABLE sys_user (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
  password    VARCHAR(64)  NOT NULL COMMENT 'MD5密码',
  role        VARCHAR(20)  NOT NULL COMMENT '角色 ADMIN/DOCTOR/PATIENT',
  real_name   VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像',
  status      TINYINT      DEFAULT 1 COMMENT '1启用 0禁用',
  deleted     TINYINT      DEFAULT 0,
  create_time DATETIME     DEFAULT NULL,
  update_time DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 科室表
-- ------------------------------------------------------------
CREATE TABLE department (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100) NOT NULL COMMENT '科室名称',
  location    VARCHAR(100) DEFAULT NULL COMMENT '位置',
  category    VARCHAR(50)  DEFAULT NULL COMMENT '科室分类',
  intro       VARCHAR(500) DEFAULT NULL COMMENT '简介',
  deleted     TINYINT      DEFAULT 0,
  create_time DATETIME     DEFAULT NULL,
  update_time DATETIME     DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

-- ------------------------------------------------------------
-- 3. 医生表
-- ------------------------------------------------------------
CREATE TABLE doctor (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  user_id       BIGINT        DEFAULT NULL COMMENT '关联用户id',
  name          VARCHAR(50)   NOT NULL COMMENT '姓名',
  title         VARCHAR(50)   DEFAULT NULL COMMENT '职称',
  department_id BIGINT        NOT NULL COMMENT '所属科室',
  specialty     VARCHAR(500)  DEFAULT NULL COMMENT '擅长领域',
  intro         VARCHAR(500)  DEFAULT NULL COMMENT '简介',
  avatar        VARCHAR(255)  DEFAULT NULL COMMENT '头像',
  reg_fee       DECIMAL(10,2) DEFAULT 0 COMMENT '挂号费',
  deleted       TINYINT       DEFAULT 0,
  create_time   DATETIME      DEFAULT NULL,
  update_time   DATETIME      DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_doctor_dept (department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- ------------------------------------------------------------
-- 4. 患者表
-- ------------------------------------------------------------
CREATE TABLE patient (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       DEFAULT NULL COMMENT '关联用户id',
  name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  gender      VARCHAR(10)  DEFAULT NULL COMMENT '性别',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  id_card     VARCHAR(30)  DEFAULT NULL COMMENT '身份证号',
  birthday    DATE         DEFAULT NULL COMMENT '出生日期',
  deleted     TINYINT      DEFAULT 0,
  create_time DATETIME     DEFAULT NULL,
  update_time DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_patient_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='患者表';

-- ------------------------------------------------------------
-- 5. 排班表
-- ------------------------------------------------------------
CREATE TABLE schedule (
  id            BIGINT   NOT NULL AUTO_INCREMENT,
  doctor_id     BIGINT   NOT NULL COMMENT '医生id',
  schedule_date DATE     NOT NULL COMMENT '出诊日期',
  period        VARCHAR(10) NOT NULL COMMENT 'AM上午/PM下午',
  total         INT      DEFAULT 0 COMMENT '号源总数',
  remain        INT      DEFAULT 0 COMMENT '剩余号源',
  status        TINYINT  DEFAULT 1 COMMENT '1正常 0停诊',
  deleted       TINYINT  DEFAULT 0,
  create_time   DATETIME DEFAULT NULL,
  update_time   DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_schedule_doctor_date (doctor_id, schedule_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班表';

-- ------------------------------------------------------------
-- 6. 预约挂号表（含叫号队列字段）
-- ------------------------------------------------------------
CREATE TABLE appointment (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  patient_id       BIGINT        NOT NULL COMMENT '患者id',
  doctor_id        BIGINT        NOT NULL COMMENT '医生id',
  department_id    BIGINT        NOT NULL COMMENT '科室id',
  schedule_id      BIGINT        DEFAULT NULL COMMENT '排班id',
  appointment_date DATE          NOT NULL COMMENT '就诊日期',
  period           VARCHAR(10)   NOT NULL COMMENT 'AM/PM',
  queue_no         INT           DEFAULT NULL COMMENT '排队序号',
  status           TINYINT       DEFAULT 0 COMMENT '0待就诊 1就诊中 2已完成 3已过号 4已取消',
  fee              DECIMAL(10,2) DEFAULT 0 COMMENT '挂号费',
  deleted          TINYINT       DEFAULT 0,
  create_time      DATETIME      DEFAULT NULL,
  update_time      DATETIME      DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_appt_patient (patient_id),
  KEY idx_appt_doctor (doctor_id),
  KEY idx_appt_schedule (schedule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约挂号表';

-- ------------------------------------------------------------
-- 7. 病历表
-- ------------------------------------------------------------
CREATE TABLE medical_record (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  appointment_id   BIGINT       NOT NULL COMMENT '挂号id',
  patient_id       BIGINT       NOT NULL COMMENT '患者id',
  doctor_id        BIGINT       NOT NULL COMMENT '医生id',
  chief_complaint  VARCHAR(500) DEFAULT NULL COMMENT '主诉',
  present_illness  VARCHAR(1000) DEFAULT NULL COMMENT '现病史',
  diagnosis        VARCHAR(500) DEFAULT NULL COMMENT '诊断',
  advice           VARCHAR(1000) DEFAULT NULL COMMENT '医嘱',
  deleted          TINYINT      DEFAULT 0,
  create_time      DATETIME     DEFAULT NULL,
  update_time      DATETIME     DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_mr_appt (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病历表';

-- ------------------------------------------------------------
-- 8. 药品表
-- ------------------------------------------------------------
CREATE TABLE drug (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100)  NOT NULL COMMENT '药品名称',
  spec        VARCHAR(100)  DEFAULT NULL COMMENT '规格',
  unit        VARCHAR(20)   DEFAULT NULL COMMENT '单位',
  price       DECIMAL(10,2) DEFAULT 0 COMMENT '单价',
  stock       INT           DEFAULT 0 COMMENT '库存',
  deleted     TINYINT       DEFAULT 0,
  create_time DATETIME      DEFAULT NULL,
  update_time DATETIME      DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

-- ------------------------------------------------------------
-- 9. 处方表
-- ------------------------------------------------------------
CREATE TABLE prescription (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  appointment_id BIGINT        NOT NULL COMMENT '挂号id',
  patient_id     BIGINT        NOT NULL COMMENT '患者id',
  doctor_id      BIGINT        NOT NULL COMMENT '医生id',
  total_amount   DECIMAL(10,2) DEFAULT 0 COMMENT '总金额',
  status         TINYINT       DEFAULT 0 COMMENT '0待缴费 1已缴费 2已退费',
  deleted        TINYINT       DEFAULT 0,
  create_time    DATETIME      DEFAULT NULL,
  update_time    DATETIME      DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_rx_appt (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

-- ------------------------------------------------------------
-- 10. 处方明细表
-- ------------------------------------------------------------
CREATE TABLE prescription_item (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  prescription_id BIGINT        NOT NULL COMMENT '处方id',
  drug_id         BIGINT        DEFAULT NULL COMMENT '药品id',
  drug_name       VARCHAR(100)  DEFAULT NULL COMMENT '药品名称',
  quantity        INT           DEFAULT 1 COMMENT '数量',
  unit_price      DECIMAL(10,2) DEFAULT 0 COMMENT '单价',
  amount          DECIMAL(10,2) DEFAULT 0 COMMENT '小计',
  deleted         TINYINT       DEFAULT 0,
  create_time     DATETIME      DEFAULT NULL,
  update_time     DATETIME      DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_rxi_rx (prescription_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方明细表';

-- ------------------------------------------------------------
-- 11. 缴费记录表
-- ------------------------------------------------------------
CREATE TABLE payment (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  prescription_id BIGINT        NOT NULL COMMENT '处方id',
  appointment_id  BIGINT        NOT NULL COMMENT '挂号id',
  patient_id      BIGINT        NOT NULL COMMENT '患者id',
  amount          DECIMAL(10,2) DEFAULT 0 COMMENT '缴费金额',
  status          TINYINT       DEFAULT 1 COMMENT '1已缴费 2已退费',
  pay_time        DATETIME      DEFAULT NULL COMMENT '缴费时间',
  deleted         TINYINT       DEFAULT 0,
  create_time     DATETIME      DEFAULT NULL,
  update_time     DATETIME      DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_pay_rx (prescription_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费记录表';

-- ============================================================
-- 初始化数据
-- 所有测试账号密码统一为 123456（MD5：e10adc3949ba59abbe56e057f20f883e）
-- ============================================================

-- ---------- 用户表 ----------
INSERT INTO sys_user (id, username, password, role, real_name, phone, status, deleted, create_time, update_time) VALUES
(1,  'admin',     'e10adc3949ba59abbe56e057f20f883e', 'ADMIN',   '系统管理员', '13800000001', 1, 0, NOW(), NOW()),
(2,  'doctor01',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '李建华',    '13800000002', 1, 0, NOW(), NOW()),
(3,  'doctor02',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '王秀兰',    '13800000003', 1, 0, NOW(), NOW()),
(4,  'doctor03',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '张伟',      '13800000004', 1, 0, NOW(), NOW()),
(5,  'doctor04',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '刘芳',      '13800000005', 1, 0, NOW(), NOW()),
(6,  'doctor05',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '陈志强',    '13800000006', 1, 0, NOW(), NOW()),
(7,  'doctor06',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '杨丽',      '13800000007', 1, 0, NOW(), NOW()),
(8,  'doctor07',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '赵国庆',    '13800000008', 1, 0, NOW(), NOW()),
(9,  'doctor08',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '孙敏',      '13800000009', 1, 0, NOW(), NOW()),
(10, 'doctor09',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '周涛',      '13800000010', 1, 0, NOW(), NOW()),
(11, 'doctor10',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '吴静',      '13800000011', 1, 0, NOW(), NOW()),
(12, 'doctor11',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '郑海燕',    '13800000012', 1, 0, NOW(), NOW()),
(13, 'doctor12',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '王磊',      '13800000013', 1, 0, NOW(), NOW()),
(14, 'doctor13',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '冯雪',      '13800000014', 1, 0, NOW(), NOW()),
(15, 'doctor14',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '何军',      '13800000015', 1, 0, NOW(), NOW()),
(16, 'doctor15',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '高圆圆',    '13800000016', 1, 0, NOW(), NOW()),
(17, 'doctor16',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '罗晓明',    '13800000017', 1, 0, NOW(), NOW()),
(18, 'doctor17',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '谢琳',      '13800000018', 1, 0, NOW(), NOW()),
(19, 'doctor18',  'e10adc3949ba59abbe56e057f20f883e', 'DOCTOR',  '唐健',      '13800000019', 1, 0, NOW(), NOW()),
(20, 'patient01', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '张小明',    '13900000001', 1, 0, NOW(), NOW()),
(21, 'patient02', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '李红',      '13900000002', 1, 0, NOW(), NOW()),
(22, 'patient03', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '王军',      '13900000003', 1, 0, NOW(), NOW()),
(23, 'patient04', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '赵丽华',    '13900000004', 1, 0, NOW(), NOW()),
(24, 'patient05', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '陈晨',      '13900000005', 1, 0, NOW(), NOW()),
(25, 'patient06', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '刘洋',      '13900000006', 1, 0, NOW(), NOW()),
(26, 'patient07', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '杨雪',      '13900000007', 1, 0, NOW(), NOW()),
(27, 'patient08', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '周建国',    '13900000008', 1, 0, NOW(), NOW()),
(28, 'patient09', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '吴丹',      '13900000009', 1, 0, NOW(), NOW()),
(29, 'patient10', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '郑文杰',    '13900000010', 1, 0, NOW(), NOW()),
(30, 'patient11', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '孙晓梅',    '13900000011', 1, 0, NOW(), NOW()),
(31, 'patient12', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '何欣怡',    '13900000012', 1, 0, NOW(), NOW()),
(32, 'patient13', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '高强',      '13900000013', 1, 0, NOW(), NOW()),
(33, 'patient14', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '罗佳',      '13900000014', 1, 0, NOW(), NOW()),
(34, 'patient15', 'e10adc3949ba59abbe56e057f20f883e', 'PATIENT', '谢涛',      '13900000015', 1, 0, NOW(), NOW());

-- ---------- 科室表 ----------
INSERT INTO department (id, name, location, category, intro, deleted, create_time, update_time) VALUES
(1,  '心血管内科', '门诊楼3层', '内科',   '诊治冠心病、高血压、心律失常、心力衰竭等心血管系统疾病。', 0, NOW(), NOW()),
(2,  '呼吸内科',   '门诊楼3层', '内科',   '诊治哮喘、慢阻肺、肺炎、支气管炎等呼吸系统疾病。', 0, NOW(), NOW()),
(3,  '消化内科',   '门诊楼4层', '内科',   '诊治胃炎、胃溃疡、肝炎、胰腺炎等消化系统疾病。', 0, NOW(), NOW()),
(4,  '骨科',       '门诊楼5层', '外科',   '诊治骨折、关节疾病、脊柱疾病及运动损伤等。', 0, NOW(), NOW()),
(5,  '儿科',       '门诊楼2层', '儿科',   '儿童常见病、多发病及新生儿疾病的诊治。', 0, NOW(), NOW()),
(6,  '神经内科',   '门诊楼3层', '内科',   '诊治脑血管病、癫痫、帕金森病、头痛等神经系统疾病。', 0, NOW(), NOW()),
(7,  '妇科',       '门诊楼6层', '妇产科', '妇科炎症、妇科肿瘤、月经不调及围产保健等。', 0, NOW(), NOW()),
(8,  '皮肤科',     '门诊楼6层', '皮肤科', '湿疹、痤疮、荨麻疹、银屑病等皮肤疾病诊治。', 0, NOW(), NOW()),
(9,  '眼科',       '门诊楼7层', '五官科', '白内障、青光眼、屈光不正及眼底疾病诊治。', 0, NOW(), NOW()),
(10, '耳鼻喉科',   '门诊楼7层', '五官科', '中耳炎、鼻炎、咽喉炎及听力障碍诊治。', 0, NOW(), NOW()),
(11, '口腔科',     '门诊楼8层', '五官科', '牙体牙髓、口腔修复、口腔正畸及牙周疾病诊治。', 0, NOW(), NOW()),
(12, '内分泌科',   '门诊楼4层', '内科',   '糖尿病、甲状腺疾病、肥胖症等内分泌代谢疾病诊治。', 0, NOW(), NOW()),
(13, '肾内科',     '门诊楼4层', '内科',   '肾炎、肾病综合征、肾功能不全等肾脏疾病诊治。', 0, NOW(), NOW()),
(14, '泌尿外科',   '门诊楼5层', '外科',   '泌尿系结石、前列腺疾病、泌尿系肿瘤等诊治。', 0, NOW(), NOW()),
(15, '中医科',     '门诊楼2层', '中医科', '中医内科调理、针灸推拿及康复理疗。', 0, NOW(), NOW());

-- ---------- 医生表 ----------
INSERT INTO doctor (id, user_id, name, title, department_id, specialty, intro, avatar, reg_fee, deleted, create_time, update_time) VALUES
(1,  2,  '李建华', '主任医师',   1,  '冠心病介入治疗、高血压病、心力衰竭', '从事心血管内科临床工作30余年，擅长冠心病、高血压及心力衰竭的综合诊治。', NULL, 20.00, 0, NOW(), NOW()),
(2,  3,  '王秀兰', '副主任医师', 1,  '心律失常、心脏起搏器植入', '擅长各类心律失常的诊治及起搏器植入。', NULL, 15.00, 0, NOW(), NOW()),
(3,  4,  '张伟',   '主任医师',   2,  '支气管哮喘、慢阻肺、肺部感染', '呼吸系统疾病诊治经验丰富，尤其擅长哮喘与慢阻肺的规范化管理。', NULL, 20.00, 0, NOW(), NOW()),
(4,  5,  '刘芳',   '主治医师',   2,  '肺部感染、慢性咳嗽', '专注呼吸道感染及慢性咳嗽的诊治。', NULL, 10.00, 0, NOW(), NOW()),
(5,  6,  '陈志强', '主任医师',   3,  '胃炎、胃溃疡、消化道出血', '消化系统疑难疾病诊治专家，擅长胃肠镜诊疗。', NULL, 20.00, 0, NOW(), NOW()),
(6,  7,  '杨丽',   '副主任医师', 3,  '慢性肝病、脂肪肝、肝硬化', '擅长各类肝病的中西医结合诊治。', NULL, 15.00, 0, NOW(), NOW()),
(7,  8,  '赵国庆', '主任医师',   4,  '关节置换、脊柱外科', '骨科关节与脊柱疾病诊治专家。', NULL, 25.00, 0, NOW(), NOW()),
(8,  9,  '孙敏',   '副主任医师', 4,  '脊柱退行性疾病、椎间盘突出', '擅长脊柱外科微创手术。', NULL, 15.00, 0, NOW(), NOW()),
(9,  10, '周涛',   '主治医师',   4,  '运动损伤、骨折创伤', '擅长运动损伤及四肢骨折的诊治。', NULL, 10.00, 0, NOW(), NOW()),
(10, 11, '吴静',   '主任医师',   5,  '小儿呼吸系统疾病、哮喘', '儿科呼吸疾病诊治专家。', NULL, 20.00, 0, NOW(), NOW()),
(11, 12, '郑海燕', '副主任医师', 5,  '新生儿疾病、儿童保健', '擅长新生儿常见病及儿童生长发育评估。', NULL, 15.00, 0, NOW(), NOW()),
(12, 13, '王磊',   '主治医师',   5,  '小儿消化系统疾病', '专注小儿腹泻、厌食等消化疾病。', NULL, 10.00, 0, NOW(), NOW()),
(13, 14, '冯雪',   '主任医师',   6,  '脑血管病、帕金森病', '神经内科疑难疾病诊治专家。', NULL, 20.00, 0, NOW(), NOW()),
(14, 15, '何军',   '副主任医师', 6,  '癫痫、头痛、眩晕', '擅长癫痫的规范化治疗。', NULL, 15.00, 0, NOW(), NOW()),
(15, 16, '高圆圆', '主治医师',   7,  '妇科炎症、月经不调', '擅长妇科常见病诊治。', NULL, 10.00, 0, NOW(), NOW()),
(16, 17, '罗晓明', '主任医师',   7,  '妇科肿瘤、宫腔镜手术', '妇科肿瘤综合诊治专家。', NULL, 20.00, 0, NOW(), NOW()),
(17, 18, '谢琳',   '副主任医师', 8,  '湿疹、痤疮、银屑病', '擅长常见皮肤病的诊治。', NULL, 15.00, 0, NOW(), NOW()),
(18, 19, '唐健',   '主治医师',   9,  '白内障、青光眼', '擅长白内障及青光眼的手术治疗。', NULL, 10.00, 0, NOW(), NOW());

-- ---------- 患者表 ----------
INSERT INTO patient (id, user_id, name, gender, phone, id_card, birthday, deleted, create_time, update_time) VALUES
(1,  20, '张小明', '男', '13900000001', '110101199003011234', '1990-03-01', 0, NOW(), NOW()),
(2,  21, '李红',   '女', '13900000002', '110101198805154321', '1988-05-15', 0, NOW(), NOW()),
(3,  22, '王军',   '男', '13900000003', '110101199212207654', '1992-12-20', 0, NOW(), NOW()),
(4,  23, '赵丽华', '女', '13900000004', '110101198701018765', '1987-01-01', 0, NOW(), NOW()),
(5,  24, '陈晨',   '男', '13900000005', '110101199506061112', '1995-06-06', 0, NOW(), NOW()),
(6,  25, '刘洋',   '男', '13900000006', '110101199809092222', '1998-09-09', 0, NOW(), NOW()),
(7,  26, '杨雪',   '女', '13900000007', '110101199104043333', '1991-04-04', 0, NOW(), NOW()),
(8,  27, '周建国', '男', '13900000008', '110101197511114444', '1975-11-11', 0, NOW(), NOW()),
(9,  28, '吴丹',   '女', '13900000009', '110101199302025555', '1993-02-02', 0, NOW(), NOW()),
(10, 29, '郑文杰', '男', '13900000010', '110101199607076666', '1996-07-07', 0, NOW(), NOW()),
(11, 30, '孙晓梅', '女', '13900000011', '110101198910107777', '1989-10-10', 0, NOW(), NOW()),
(12, 31, '何欣怡', '女', '13900000012', '110101199912128888', '1999-12-12', 0, NOW(), NOW()),
(13, 32, '高强',   '男', '13900000013', '110101198606069999', '1986-06-06', 0, NOW(), NOW()),
(14, 33, '罗佳',   '女', '13900000014', '110101199408081010', '1994-08-08', 0, NOW(), NOW()),
(15, 34, '谢涛',   '男', '13900000015', '110101199705051111', '1997-05-05', 0, NOW(), NOW());

-- ---------- 排班表：2026-09-10 至 2026-09-22，全部医生，上午/下午 ----------
-- id 规则：(doctor_id - 1) * 26 + 天序号 * 2 + 时段序号 + 1（天序号0=09-10，时段0=AM 1=PM）
INSERT INTO schedule (id, doctor_id, schedule_date, period, total, remain, status, deleted, create_time, update_time)
SELECT
  (d.id - 1) * 26 + k.n * 2 + p.n + 1,
  d.id,
  DATE_ADD('2026-09-10', INTERVAL k.n DAY),
  IF(p.n = 0, 'AM', 'PM'),
  IF(p.n = 0, 20, 15),
  IF(p.n = 0, 20, 15),
  1,
  0,
  NOW(),
  NOW()
FROM doctor d
CROSS JOIN (
  SELECT 0 n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
  UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
  UNION ALL SELECT 10 UNION ALL SELECT 11 UNION ALL SELECT 12
) k
CROSS JOIN (SELECT 0 n UNION ALL SELECT 1) p;

-- 停诊演示：医生18 唐健 在 2026-09-18 下午停诊
UPDATE schedule SET status = 0, update_time = NOW()
WHERE doctor_id = 18 AND schedule_date = '2026-09-18' AND period = 'PM';

-- ---------- 预约挂号表 ----------
-- 状态：0待就诊 1就诊中 2已完成 3已过号 4已取消
INSERT INTO appointment
(id, patient_id, doctor_id, department_id, schedule_id, appointment_date, period, queue_no, status, fee, deleted, create_time, update_time) VALUES
(1,  1,  1,  1,  NULL, '2026-09-10', 'AM', 1, 2, 20.00, 0, '2026-09-08 09:10:00', NOW()),
(2,  2,  1,  1,  NULL, '2026-09-10', 'AM', 2, 2, 20.00, 0, '2026-09-08 10:20:00', NOW()),
(3,  3,  2,  1,  NULL, '2026-09-11', 'AM', 1, 2, 15.00, 0, '2026-09-09 08:30:00', NOW()),
(4,  4,  3,  2,  NULL, '2026-09-11', 'PM', 1, 2, 20.00, 0, '2026-09-09 14:00:00', NOW()),
(5,  5,  4,  2,  NULL, '2026-09-12', 'AM', 1, 2, 10.00, 0, '2026-09-10 09:00:00', NOW()),
(6,  6,  5,  3,  NULL, '2026-09-12', 'AM', 1, 2, 20.00, 0, '2026-09-10 09:30:00', NOW()),
(7,  7,  6,  3,  NULL, '2026-09-13', 'AM', 1, 2, 15.00, 0, '2026-09-11 08:50:00', NOW()),
(8,  8,  7,  4,  NULL, '2026-09-13', 'PM', 1, 2, 25.00, 0, '2026-09-11 13:40:00', NOW()),
(9,  9,  8,  4,  NULL, '2026-09-14', 'AM', 1, 2, 15.00, 0, '2026-09-12 09:05:00', NOW()),
(10, 10, 9,  4,  NULL, '2026-09-14', 'AM', 2, 3, 10.00, 0, '2026-09-12 10:15:00', NOW()),
(11, 11, 10, 5,  NULL, '2026-09-14', 'PM', 1, 2, 20.00, 0, '2026-09-12 14:30:00', NOW()),
(12, 12, 11, 5,  NULL, '2026-09-15', 'AM', 1, 3, 15.00, 0, '2026-09-13 08:40:00', NOW()),
(13, 13, 12, 5,  NULL, '2026-09-15', 'AM', 2, 2, 10.00, 0, '2026-09-13 09:20:00', NOW()),
(14, 14, 13, 6,  NULL, '2026-09-15', 'PM', 1, 2, 20.00, 0, '2026-09-13 14:10:00', NOW()),
(15, 15, 14, 6,  NULL, '2026-09-16', 'AM', 1, 0, 15.00, 0, '2026-09-14 08:30:00', NOW()),
(16, 1,  2,  1,  NULL, '2026-09-16', 'AM', 2, 0, 15.00, 0, '2026-09-15 09:00:00', NOW()),
(17, 2,  15, 7,  NULL, '2026-09-16', 'PM', 1, 0, 10.00, 0, '2026-09-15 14:00:00', NOW()),
(18, 3,  16, 7,  NULL, '2026-09-17', 'AM', 1, 0, 20.00, 0, '2026-09-16 08:20:00', NOW()),
(19, 4,  17, 8,  NULL, '2026-09-17', 'AM', 1, 0, 15.00, 0, '2026-09-16 09:10:00', NOW()),
(20, 5,  18, 9,  NULL, '2026-09-18', 'PM', 1, 4, 10.00, 0, '2026-09-16 10:00:00', NOW());

-- 回填 schedule_id
UPDATE appointment a
JOIN schedule s ON s.doctor_id = a.doctor_id AND s.schedule_date = a.appointment_date AND s.period = a.period
SET a.schedule_id = s.id;

-- 根据预约回填剩余号源（已取消不占用号源）
UPDATE schedule s
SET s.remain = s.total - (
  SELECT COUNT(*) FROM appointment a WHERE a.schedule_id = s.id AND a.status <> 4 AND a.deleted = 0
);

-- ---------- 病历表 ----------
INSERT INTO medical_record (id, appointment_id, patient_id, doctor_id, chief_complaint, present_illness, diagnosis, advice, deleted, create_time, update_time) VALUES
(1,  1,  1,  1,  '反复胸闷胸痛1周', '患者近1周活动后胸闷，休息可缓解，伴心悸。', '冠心病，不稳定型心绞痛', '低盐低脂饮食，规律服药，避免剧烈运动，定期复查心电图。', 0, NOW(), NOW()),
(2,  2,  2,  1,  '头晕伴血压升高3天', '自测血压160/95mmHg，伴头晕。', '高血压病2级', '口服降压药，每日监测血压，控制钠盐摄入。', 0, NOW(), NOW()),
(3,  3,  3,  2,  '心悸气短2周', '阵发性心悸，动态心电图提示频发室性早搏。', '心律失常（室性早搏）', '规律服用抗心律失常药，避免浓茶咖啡，定期复查。', 0, NOW(), NOW()),
(4,  4,  4,  3,  '咳嗽咳痰5天', '受凉后咳嗽，咳黄痰，伴发热38.2℃。', '急性支气管炎', '抗感染治疗，多饮水，注意休息。', 0, NOW(), NOW()),
(5,  5,  5,  4,  '发热伴咽痛3天', '咽痛、发热，扁桃体肿大。', '急性扁桃体炎', '抗感染、退热对症治疗，清淡饮食。', 0, NOW(), NOW()),
(6,  6,  6,  5,  '上腹痛伴反酸1月', '进食后上腹痛，伴反酸嗳气。', '慢性胃炎', '抑酸护胃治疗，规律饮食，戒烟酒。', 0, NOW(), NOW()),
(7,  7,  7,  6,  '乏力纳差2周', '乏力、食欲下降，肝功能异常。', '脂肪肝', '控制饮食，加强运动，保肝治疗。', 0, NOW(), NOW()),
(8,  8,  8,  7,  '右膝关节疼痛半年', '右膝活动后疼痛加重，X线示骨关节炎。', '右膝骨关节炎', '避免负重，物理治疗，必要时关节腔注射。', 0, NOW(), NOW()),
(9,  9,  9,  8,  '腰痛伴下肢麻木1月', '久坐后腰痛，右下肢放射性麻木。', '腰椎间盘突出症', '卧硬板床休息，牵引理疗，避免弯腰负重。', 0, NOW(), NOW()),
(10, 11, 11, 10, '小儿咳嗽发热3天', '咳嗽、发热38.5℃，精神可。', '小儿上呼吸道感染', '多饮水，退热对症，观察病情变化。', 0, NOW(), NOW()),
(11, 13, 13, 12, '小儿腹泻2天', '水样便5次/日，无发热。', '小儿急性腹泻', '口服补液盐，蒙脱石散，清淡饮食。', 0, NOW(), NOW()),
(12, 14, 14, 13, '头痛伴视物模糊3天', '阵发性头痛，伴视物模糊。', '偏头痛', '规律作息，避免诱因，发作时服药。', 0, NOW(), NOW());

-- ---------- 药品表 ----------
INSERT INTO drug (id, name, spec, unit, price, stock, deleted, create_time, update_time) VALUES
(1,  '阿莫西林胶囊',      '0.25g*24粒',   '盒', 12.50, 500, 0, NOW(), NOW()),
(2,  '布洛芬缓释胶囊',    '0.3g*20粒',    '盒', 15.80, 400, 0, NOW(), NOW()),
(3,  '头孢克肟分散片',    '0.1g*12片',    '盒', 28.60, 300, 0, NOW(), NOW()),
(4,  '阿奇霉素片',        '0.25g*6片',    '盒', 22.00, 260, 0, NOW(), NOW()),
(5,  '奥美拉唑肠溶胶囊',  '20mg*14粒',    '盒', 18.50, 350, 0, NOW(), NOW()),
(6,  '复方氨酚烷胺片',    '12片',         '盒', 10.00, 600, 0, NOW(), NOW()),
(7,  '蒙脱石散',          '3g*10袋',      '盒', 16.00, 450, 0, NOW(), NOW()),
(8,  '左氧氟沙星片',      '0.5g*7片',     '盒', 25.40, 200, 0, NOW(), NOW()),
(9,  '二甲双胍片',        '0.5g*20片',    '盒', 8.60,  520, 0, NOW(), NOW()),
(10, '硝苯地平缓释片',    '20mg*30片',    '盒', 19.80, 380, 0, NOW(), NOW()),
(11, '阿托伐他汀钙片',    '20mg*14片',    '盒', 42.00, 280, 0, NOW(), NOW()),
(12, '氯吡格雷片',        '75mg*7片',     '盒', 35.60, 220, 0, NOW(), NOW()),
(13, '奥司他韦胶囊',      '75mg*10粒',    '盒', 68.00, 180, 0, NOW(), NOW()),
(14, '连花清瘟胶囊',      '0.35g*24粒',   '盒', 24.00, 400, 0, NOW(), NOW()),
(15, '感冒灵颗粒',        '10g*9袋',      '盒', 12.80, 500, 0, NOW(), NOW()),
(16, '维生素C片',         '100mg*100片',  '瓶', 6.50,  700, 0, NOW(), NOW()),
(17, '钙尔奇D片',         '600mg*60片',   '瓶', 39.00, 300, 0, NOW(), NOW()),
(18, '云南白药气雾剂',    '85g+30g',      '盒', 32.50, 150, 0, NOW(), NOW()),
(19, '双氯芬酸钠缓释片',  '75mg*10片',    '盒', 14.20, 260, 0, NOW(), NOW()),
(20, '地塞米松片',        '0.75mg*100片', '瓶', 5.80,  320, 0, NOW(), NOW());

-- ---------- 处方表 ----------
-- 状态：0待缴费 1已缴费 2已退费
INSERT INTO prescription (id, appointment_id, patient_id, doctor_id, total_amount, status, deleted, create_time, update_time) VALUES
(1,  1,  1,  1,  73.60, 1, 0, '2026-09-10 10:00:00', NOW()),
(2,  2,  2,  1,  19.80, 1, 0, '2026-09-10 11:00:00', NOW()),
(3,  3,  3,  2,  77.10, 1, 0, '2026-09-11 10:30:00', NOW()),
(4,  4,  4,  3,  25.40, 1, 0, '2026-09-11 15:30:00', NOW()),
(5,  6,  6,  5,  18.50, 1, 0, '2026-09-12 10:00:00', NOW()),
(6,  8,  8,  7,  62.50, 1, 0, '2026-09-13 15:00:00', NOW()),
(7,  9,  9,  8,  14.20, 0, 0, '2026-09-14 10:00:00', NOW()),
(8,  11, 11, 10,  16.00, 0, 0, '2026-09-14 16:00:00', NOW()),
(9,  14, 14, 13,  68.00, 1, 0, '2026-09-15 15:00:00', NOW());

-- ---------- 处方明细表 ----------
INSERT INTO prescription_item (id, prescription_id, drug_id, drug_name, quantity, unit_price, amount, deleted, create_time, update_time) VALUES
(1,  1, 1,  '阿莫西林胶囊',     2, 12.50, 25.00, 0, NOW(), NOW()),
(2,  1, 2,  '布洛芬缓释胶囊',   1, 15.80, 15.80, 0, NOW(), NOW()),
(3,  1, 16, '维生素C片',        2, 6.50,  13.00, 0, NOW(), NOW()),
(4,  1, 10, '硝苯地平缓释片',   1, 19.80, 19.80, 0, NOW(), NOW()),
(5,  2, 10, '硝苯地平缓释片',   1, 19.80, 19.80, 0, NOW(), NOW()),
(6,  3, 11, '阿托伐他汀钙片',   1, 42.00, 42.00, 0, NOW(), NOW()),
(7,  3, 16, '维生素C片',        1, 6.50,  6.50,  0, NOW(), NOW()),
(8,  3, 3,  '头孢克肟分散片',   1, 28.60, 28.60, 0, NOW(), NOW()),
(9,  4, 8,  '左氧氟沙星片',     1, 25.40, 25.40, 0, NOW(), NOW()),
(10, 5, 5,  '奥美拉唑肠溶胶囊', 1, 18.50, 18.50, 0, NOW(), NOW()),
(11, 6, 2,  '布洛芬缓释胶囊',   1, 15.80, 15.80, 0, NOW(), NOW()),
(12, 6, 19, '双氯芬酸钠缓释片', 1, 14.20, 14.20, 0, NOW(), NOW()),
(13, 6, 18, '云南白药气雾剂',   1, 32.50, 32.50, 0, NOW(), NOW()),
(14, 7, 19, '双氯芬酸钠缓释片', 1, 14.20, 14.20, 0, NOW(), NOW()),
(15, 8, 7,  '蒙脱石散',         1, 16.00, 16.00, 0, NOW(), NOW()),
(16, 9, 13, '奥司他韦胶囊',     1, 68.00, 68.00, 0, NOW(), NOW());

-- ---------- 缴费记录表 ----------
INSERT INTO payment (id, prescription_id, appointment_id, patient_id, amount, status, pay_time, deleted, create_time, update_time) VALUES
(1, 1, 1,  1,  73.60, 1, '2026-09-10 10:05:00', 0, NOW(), NOW()),
(2, 2, 2,  2,  19.80, 1, '2026-09-10 11:05:00', 0, NOW(), NOW()),
(3, 3, 3,  3,  77.10, 1, '2026-09-11 10:35:00', 0, NOW(), NOW()),
(4, 4, 4,  4,  25.40, 1, '2026-09-11 15:35:00', 0, NOW(), NOW()),
(5, 5, 6,  6,  18.50, 1, '2026-09-12 10:05:00', 0, NOW(), NOW()),
(6, 6, 8,  8,  62.50, 1, '2026-09-13 15:05:00', 0, NOW(), NOW()),
(7, 9, 14, 14, 68.00, 1, '2026-09-15 15:05:00', 0, NOW(), NOW());
