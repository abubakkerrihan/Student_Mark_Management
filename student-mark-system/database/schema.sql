CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

CREATE TABLE IF NOT EXISTS StudentMarks (
    StudentID   INT          NOT NULL AUTO_INCREMENT,
    StudentName VARCHAR(100) NOT NULL,
    Subject     VARCHAR(50)  NOT NULL,
    Marks       INT          NOT NULL,
    ExamDate    DATE         NOT NULL,
    PRIMARY KEY (StudentID)
);
