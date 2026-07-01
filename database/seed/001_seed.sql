USE hospital_registration;

-- 默认后台管理员，便于首次部署和期末答辩演示登录。
INSERT INTO admin_users (username, display_name, password_hash, enabled)
SELECT 'admin', '系统管理员', CONCAT('SHA256$', SHA2('admin123', 256)), 1
WHERE NOT EXISTS (SELECT 1 FROM admin_users WHERE username = 'admin');

-- 基础科室和医生数据，保证系统初始化后即可体验预约流程。
INSERT IGNORE INTO departments (name, location, description, enabled)
VALUES
  ('内科', '门诊楼 2F', '常见内科疾病诊疗', 1),
  ('外科', '门诊楼 3F', '普通外科及术前咨询', 1),
  ('儿科', '门诊楼 1F', '儿童常见病诊疗', 1),
  ('口腔科', '医技楼 2F', '口腔检查与治疗', 1);

INSERT INTO doctors (name, title, specialty, phone, consultation_fee, status, department_id)
SELECT '张明', '主任医师', '高血压、糖尿病', '13800000001', 35.00, 'ACTIVE', d.id
FROM departments d
WHERE d.name = '内科'
  AND NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '13800000001');

INSERT INTO doctors (name, title, specialty, phone, consultation_fee, status, department_id)
SELECT '李华', '副主任医师', '普外门诊', '13800000002', 30.00, 'ACTIVE', d.id
FROM departments d
WHERE d.name = '外科'
  AND NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '13800000002');

INSERT INTO doctors (name, title, specialty, phone, consultation_fee, status, department_id)
SELECT '王芳', '主治医师', '儿童呼吸道疾病', '13800000003', 25.00, 'ACTIVE', d.id
FROM departments d
WHERE d.name = '儿科'
  AND NOT EXISTS (SELECT 1 FROM doctors WHERE phone = '13800000003');

-- 示例患者数据，用于演示后台患者管理和预约查询。
INSERT IGNORE INTO patients (name, gender, phone, id_card, birthday, address)
VALUES
  ('陈安', 'MALE', '13900000001', '110101199001010011', '1990-01-01', '北京市朝阳区'),
  ('刘静', 'FEMALE', '13900000002', '110101199502020022', '1995-02-02', '北京市海淀区');

-- 示例排班使用当前日期和明天，避免演示时排班全部过期。
INSERT INTO doctor_schedules (doctor_id, work_date, period, total_slots, booked_slots, enabled)
SELECT d.id, CURDATE(), 'MORNING', 30, 0, 1
FROM doctors d
WHERE d.phone = '13800000001'
  AND NOT EXISTS (
    SELECT 1 FROM doctor_schedules s
    WHERE s.doctor_id = d.id AND s.work_date = CURDATE() AND s.period = 'MORNING'
  );

INSERT INTO doctor_schedules (doctor_id, work_date, period, total_slots, booked_slots, enabled)
SELECT d.id, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'AFTERNOON', 24, 0, 1
FROM doctors d
WHERE d.phone = '13800000002'
  AND NOT EXISTS (
    SELECT 1 FROM doctor_schedules s
    WHERE s.doctor_id = d.id AND s.work_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND s.period = 'AFTERNOON'
  );

INSERT INTO doctor_schedules (doctor_id, work_date, period, total_slots, booked_slots, enabled)
SELECT d.id, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'MORNING', 20, 0, 1
FROM doctors d
WHERE d.phone = '13800000003'
  AND NOT EXISTS (
    SELECT 1 FROM doctor_schedules s
    WHERE s.doctor_id = d.id AND s.work_date = DATE_ADD(CURDATE(), INTERVAL 1 DAY) AND s.period = 'MORNING'
  );
