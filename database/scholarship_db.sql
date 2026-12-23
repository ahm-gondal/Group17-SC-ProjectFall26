DROP DATABASE IF EXISTS scholarship_db;
CREATE DATABASE scholarship_db;
USE scholarship_db;

CREATE TABLE PROGRAM (
    programID INT(5) AUTO_INCREMENT PRIMARY KEY,
    programName VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE ADMIN (
    adminID INT(5) AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    username VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE STUDENT (
    studentID CHAR(11) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    username VARCHAR(20) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    CGPA DECIMAL(3,2) NULL CHECK (CGPA BETWEEN 0.00 AND 4.00),
    familyIncome INT(8) NULL CHECK (familyIncome >= 0),
    programID INT(5) NOT NULL,
    FOREIGN KEY (programID) REFERENCES PROGRAM(programID) ON DELETE RESTRICT
);

CREATE TABLE SCHOLARSHIP (
    scholarshipID INT(6) AUTO_INCREMENT PRIMARY KEY,
    scholarshipTitle VARCHAR(60) NOT NULL,
    category VARCHAR(12) NOT NULL CHECK (category IN ('Need based', 'Merit based')),
    eligibilityCriteria VARCHAR(200) NOT NULL,
    minCGPA DECIMAL(3,2) NOT NULL CHECK (minCGPA BETWEEN 0.00 AND 4.00),
    maxFamilyIncome INT(8) NULL CHECK (maxFamilyIncome IS NULL OR maxFamilyIncome > 0),
    numberOfAwards INT(3) NOT NULL CHECK (numberOfAwards > 0),
    closingDate DATE NOT NULL,
    scholarshipStatus VARCHAR(15) NOT NULL DEFAULT 'Not Advertised' CHECK (scholarshipStatus IN ('Not Advertised', 'Advertised', 'Closed')),
    programID INT(5) NOT NULL,
    adminID INT(5) NOT NULL,
    FOREIGN KEY (programID) REFERENCES PROGRAM(programID) ON DELETE RESTRICT,
    FOREIGN KEY (adminID) REFERENCES ADMIN(adminID) ON DELETE RESTRICT
);

CREATE TABLE APPLICATION (
    applicationID INT(8) AUTO_INCREMENT PRIMARY KEY,
    applicationDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    applicationStatus VARCHAR(10) NOT NULL DEFAULT 'Pending' CHECK (applicationStatus IN ('Pending', 'Approved', 'Rejected')),
    CGPA DECIMAL(3,2) NOT NULL CHECK (CGPA BETWEEN 0.00 AND 4.00),
    familyIncome INT(8) NULL CHECK (familyIncome IS NULL OR familyIncome >= 0),
    remarks VARCHAR(200) NULL,
    decisionDate DATE NULL CHECK (decisionDate IS NULL OR decisionDate >= applicationDate),
    studentID CHAR(11) NOT NULL,
    scholarshipID INT(6) NOT NULL,
    adminID INT(5) NULL,
    UNIQUE (studentID, scholarshipID),
    FOREIGN KEY (studentID) REFERENCES STUDENT(studentID) ON DELETE RESTRICT,
    FOREIGN KEY (scholarshipID) REFERENCES SCHOLARSHIP(scholarshipID) ON DELETE RESTRICT,
    FOREIGN KEY (adminID) REFERENCES ADMIN(adminID) ON DELETE RESTRICT
) AUTO_INCREMENT = 50001;

INSERT INTO PROGRAM (programID, programName) VALUES
(101, 'BS Computer Science'),
(102, 'MS Computer Science');

INSERT INTO ADMIN (adminID, name, username, password) VALUES
(1, 'Scholarship Admin', 'admin', SHA2('admin12345', 256));

INSERT INTO SCHOLARSHIP (scholarshipID, scholarshipTitle, category, eligibilityCriteria, minCGPA, maxFamilyIncome, numberOfAwards, closingDate, scholarshipStatus, programID, adminID) VALUES
(2001, 'HEC Need Based Scholarship', 'Need based', 'CGPA 2.5 or above, Family income 50000 PKR or below', 2.50, 50000, 10, '2026-12-31', 'Advertised', 101, 1),
(2002, 'QAU Merit Scholarship', 'Merit based', 'CGPA 3.5 or above', 3.50, NULL, 5, '2027-01-31', 'Advertised', 101, 1),
(2003, 'HEC Need Based Scholarship', 'Need based', 'CGPA 2.5 or above, Family income 50000 PKR or below', 2.50, 50000, 5, '2026-12-31', 'Advertised', 102, 1),
(2004, 'QAU Merit Scholarship', 'Merit based', 'CGPA 3.5 or above', 3.50, NULL, 3, '2027-01-31', 'Advertised', 102, 1);

INSERT INTO STUDENT (studentID, name, username, password, CGPA, familyIncome, programID) VALUES
('04072313050', 'Ali Raza', 'ali.raza', SHA2('ali12345', 256), NULL, NULL, 101),
('04072313051', 'Sara Khan', 'sara.khan', SHA2('sara12345', 256), NULL, NULL, 101),
('04072313052', 'Usman Tariq', 'usman.tariq', SHA2('usman12345', 256), NULL, NULL, 102);
