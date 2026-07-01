-- 初始化数据库结构：包含后台账号、科室、医生、患者、排班和预约六类核心表。
CREATE DATABASE IF NOT EXISTS hospital_registration
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE hospital_registration;

-- 后台用户表：管理员和挂号员登录使用。
CREATE TABLE IF NOT EXISTS admin_users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  display_name VARCHAR(80) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  last_login_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 科室表：医生必须归属某个科室，患者预约时先按科室筛选。
CREATE TABLE IF NOT EXISTS departments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL UNIQUE,
  location VARCHAR(80),
  description VARCHAR(500),
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 医生表：保存医生资料、挂号费、在诊状态，并关联科室。
CREATE TABLE IF NOT EXISTS doctors (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL,
  title VARCHAR(60) NOT NULL,
  specialty VARCHAR(100),
  phone VARCHAR(30),
  consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  department_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_doctor_department (department_id),
  INDEX idx_doctor_status (status),
  CONSTRAINT fk_doctor_department FOREIGN KEY (department_id) REFERENCES departments(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 患者表：手机号唯一，用于患者登录和预约查询。
CREATE TABLE IF NOT EXISTS patients (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL,
  gender VARCHAR(20) NOT NULL DEFAULT 'OTHER',
  phone VARCHAR(30) NOT NULL UNIQUE,
  id_card VARCHAR(30) UNIQUE,
  birthday DATE,
  address VARCHAR(200),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 排班表：同一医生、日期、时段唯一，并记录总号源和已预约号源。
CREATE TABLE IF NOT EXISTS doctor_schedules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  doctor_id BIGINT NOT NULL,
  work_date DATE NOT NULL,
  period VARCHAR(20) NOT NULL,
  total_slots INT NOT NULL DEFAULT 20,
  booked_slots INT NOT NULL DEFAULT 0,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_schedule_work_date (work_date),
  CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id),
  CONSTRAINT uk_schedule_doctor_date_period UNIQUE (doctor_id, work_date, period),
  CONSTRAINT ck_schedule_slots CHECK (total_slots >= 0 AND booked_slots >= 0 AND booked_slots <= total_slots)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预约表：连接患者、医生和排班，记录预约号、状态、费用和取消时间。
CREATE TABLE IF NOT EXISTS appointments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  appointment_no VARCHAR(40) NOT NULL UNIQUE,
  patient_id BIGINT NOT NULL,
  doctor_id BIGINT NOT NULL,
  schedule_id BIGINT NOT NULL,
  visit_date DATE NOT NULL,
  period VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
  fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
  note VARCHAR(300),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  cancelled_at DATETIME,
  INDEX idx_appointment_status (status),
  INDEX idx_appointment_visit_date (visit_date),
  INDEX idx_appointment_patient (patient_id),
  CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patients(id),
  CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id),
  CONSTRAINT fk_appointment_schedule FOREIGN KEY (schedule_id) REFERENCES doctor_schedules(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
