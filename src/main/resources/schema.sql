-- 车辆违章信息管理系统 表结构（MySQL 8 与 H2 MySQL 模式通用）
-- 建表语句带 IF NOT EXISTS，每次启动都会执行，可重复运行。

CREATE TABLE IF NOT EXISTS role (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(45)  NOT NULL,
  code       VARCHAR(45)  NOT NULL,
  remark     VARCHAR(200),
  created_at DATETIME,
  CONSTRAINT uk_role_name UNIQUE (name),
  CONSTRAINT uk_role_code UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS menu (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id  BIGINT       NOT NULL DEFAULT 0,
  name       VARCHAR(45)  NOT NULL,
  url        VARCHAR(100),
  icon       VARCHAR(45),
  perm_key   VARCHAR(45)  NOT NULL,
  sort_order INT          NOT NULL DEFAULT 0,
  CONSTRAINT uk_menu_key UNIQUE (perm_key)
);

CREATE TABLE IF NOT EXISTS role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

CREATE TABLE IF NOT EXISTS admin_user (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(45)  NOT NULL,
  password   VARCHAR(100) NOT NULL,
  real_name  VARCHAR(45),
  role_id    BIGINT       NOT NULL,
  enabled    INT          NOT NULL DEFAULT 1,
  created_at DATETIME,
  updated_at DATETIME,
  CONSTRAINT uk_admin_username UNIQUE (username)
);

-- 车辆信息表（说明书 表 3-1）。载重单位：吨，罚款单位：元。
CREATE TABLE IF NOT EXISTS vehicle (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  plate_no          VARCHAR(45)  NOT NULL,
  record_date       DATE,
  detain_address    VARCHAR(100),
  driver            VARCHAR(45),
  carrying_in_law   DOUBLE,
  carrying_reality  DOUBLE,
  deduction         INT,
  fine_by_police    DOUBLE,
  fine_by_tm        DOUBLE,
  starting_point    VARCHAR(100),
  destination       VARCHAR(100),
  remark            VARCHAR(200),
  created_by        BIGINT,
  created_at        DATETIME,
  updated_at        DATETIME
);

-- 车辆违章表
CREATE TABLE IF NOT EXISTS violation (
  id              BIGINT AUTO_INCREMENT PRIMARY KEY,
  plate_no        VARCHAR(45) NOT NULL,
  vehicle_id      BIGINT,
  violation_date  DATE,
  location        VARCHAR(100),
  violation_type  VARCHAR(45),
  deduction       INT,
  fine_by_police  DOUBLE,
  fine_by_tm      DOUBLE,
  status          INT NOT NULL DEFAULT 0,
  officer         VARCHAR(45),
  remark          VARCHAR(200),
  created_by      BIGINT,
  created_at      DATETIME,
  updated_at      DATETIME
);

-- 系统操作日志
CREATE TABLE IF NOT EXISTS operation_log (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT,
  username    VARCHAR(45),
  operation   VARCHAR(100),
  method      VARCHAR(200),
  params      TEXT,
  ip          VARCHAR(45),
  duration_ms INT,
  success     INT DEFAULT 1,
  created_at  DATETIME
);
