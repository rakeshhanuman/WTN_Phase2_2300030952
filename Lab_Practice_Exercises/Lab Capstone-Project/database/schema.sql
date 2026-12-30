CREATE DATABASE IF NOT EXISTS student_db;
CREATE DATABASE IF NOT EXISTS course_db;
CREATE DATABASE IF NOT EXISTS marks_db;

CREATE TABLE IF NOT EXISTS student_db.student_records (
  id INT AUTO_INCREMENT PRIMARY KEY, student_name VARCHAR(255), department VARCHAR(255), email VARCHAR(255), course_id INT);
CREATE TABLE IF NOT EXISTS course_db.course_records (
  id INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(255), instructor VARCHAR(255), credits INT);
CREATE TABLE IF NOT EXISTS marks_db.marks_records (
  id INT AUTO_INCREMENT PRIMARY KEY, student_id INT, course_id INT, score DOUBLE);
CREATE TABLE IF NOT EXISTS marks_db.notification (
  id INT AUTO_INCREMENT PRIMARY KEY, message VARCHAR(255));
