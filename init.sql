-- Run once as the owner of this dedicated lab database, before starting Tomcat.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS course_system CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin;
USE course_system;

CREATE TABLE IF NOT EXISTS lab_student_accounts (
    student_id VARCHAR(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    password VARCHAR(128) NOT NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_bin;

CREATE TABLE IF NOT EXISTS lab_courses (
    course_id VARCHAR(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_bin PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    teacher_name VARCHAR(100) NOT NULL,
    credits INT NOT NULL CHECK (credits > 0),
    capacity INT NOT NULL CHECK (capacity >= 0),
    remaining INT NOT NULL,
    CONSTRAINT chk_lab_course_remaining CHECK (remaining >= 0 AND remaining <= capacity)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_bin;

START TRANSACTION;
INSERT INTO lab_student_accounts (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456')
AS seed
ON DUPLICATE KEY UPDATE student_name = seed.student_name, password = seed.password;

INSERT INTO lab_courses (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
    ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
    ('CS002', '计算机网络', '李老师', 4, 50, 8),
    ('CS003', '数据库原理', '张老师', 3, 40, 0),
    ('CS004', '操作系统', '刘老师', 4, 60, 20)
AS seed
ON DUPLICATE KEY UPDATE course_name = seed.course_name, teacher_name = seed.teacher_name,
    credits = seed.credits, capacity = seed.capacity, remaining = seed.remaining;
COMMIT;
