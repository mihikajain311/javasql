CREATE DATABASE hostel_management;
USE hostel_management;

CREATE TABLE room (
    room_id INT PRIMARY KEY AUTO_INCREMENT,
    room_no VARCHAR(10) NOT NULL,
    room_type VARCHAR(20),
    capacity INT,
    occupied INT,
    rent DECIMAL(10,2)
);

CREATE TABLE student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    gender VARCHAR(10),
    dob DATE,
    contact_no VARCHAR(15),
    email VARCHAR(50),
    admission_date DATE,
    room_id INT,
    FOREIGN KEY(room_id) REFERENCES room(room_id)
);

CREATE TABLE fees (
    fee_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT,
    amount DECIMAL(10,2),
    due_date DATE,
    paid_date DATE,
    status VARCHAR(20),
    FOREIGN KEY(student_id) REFERENCES student(student_id)
);

CREATE TABLE warden (
    warden_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50),
    contact_no VARCHAR(15),
    email VARCHAR(50)
);

CREATE TABLE maintenance (
    request_id INT PRIMARY KEY AUTO_INCREMENT,
    room_id INT,
    issue VARCHAR(100),
    request_date DATE,
    status VARCHAR(20),
    warden_id INT,
    FOREIGN KEY(room_id) REFERENCES room(room_id),
    FOREIGN KEY(warden_id) REFERENCES warden(warden_id)
);
