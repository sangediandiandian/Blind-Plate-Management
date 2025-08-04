-- 插入测试组织数据
INSERT INTO organization (id, name, parent_id, type, code, description, sort_order, status, created_by) VALUES
('org-001', '集团总部', NULL, 'GROUP', 'GROUP001', '集团总部', 1, 1, 'system'),
('org-002', '生产厂A', 'org-001', 'FACTORY', 'FACTORY001', '生产厂A', 1, 1, 'system'),
('org-003', '生产厂B', 'org-001', 'FACTORY', 'FACTORY002', '生产厂B', 2, 1, 'system'),
('org-004', '装置A1', 'org-002', 'UNIT', 'UNIT001', '装置A1', 1, 1, 'system'),
('org-005', '装置A2', 'org-002', 'UNIT', 'UNIT002', '装置A2', 2, 1, 'system'),
('org-006', '工艺单元A1-1', 'org-004', 'PROCESS', 'PROCESS001', '工艺单元A1-1', 1, 1, 'system');

-- 插入测试角色数据
INSERT INTO role (id, name, code, description, type, organization_id, sort_order, status, created_by) VALUES
('role-001', '系统管理员', 'ADMIN', '系统管理员角色', 'SYSTEM', NULL, 1, 1, 'system'),
('role-002', '工艺工程师', 'PROCESS_ENGINEER', '工艺工程师角色', 'BUSINESS', NULL, 2, 1, 'system'),
('role-003', '设备工程师', 'EQUIPMENT_ENGINEER', '设备工程师角色', 'BUSINESS', NULL, 3, 1, 'system'),
('role-004', '现场作业人员', 'FIELD_WORKER', '现场作业人员角色', 'BUSINESS', NULL, 4, 1, 'system'),
('role-005', '厂级管理员', 'FACTORY_ADMIN', '生产厂管理员', 'BUSINESS', 'org-002', 1, 1, 'system');

-- 插入测试用户数据
INSERT INTO user (id, username, password, real_name, employee_no, email, phone, organization_id, department, position, user_type, status, created_by) VALUES
('user-001', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaLO.aqd0Oqb6', '系统管理员', 'EMP001', 'admin@blindplate.com', '13800138001', 'org-001', 'IT部', '系统管理员', 'ADMIN', 1, 'system'),
('user-002', 'engineer1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaLO.aqd0Oqb6', '张工程师', 'EMP002', 'engineer1@blindplate.com', '13800138002', 'org-002', '工艺部', '工艺工程师', 'ENGINEER', 1, 'system'),
('user-003', 'worker1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBaLO.aqd0Oqb6', '李师傅', 'EMP003', 'worker1@blindplate.com', '13800138003', 'org-004', '检修班', '检修工', 'WORKER', 1, 'system');

-- 插入用户角色关联数据
INSERT INTO user_role (id, user_id, role_id, created_by) VALUES
('ur-001', 'user-001', 'role-001', 'system'),
('ur-002', 'user-002', 'role-002', 'system'),
('ur-003', 'user-002', 'role-005', 'system'),
('ur-004', 'user-003', 'role-004', 'system');