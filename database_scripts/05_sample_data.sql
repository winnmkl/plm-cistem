/* ==================================================
   5. INSERT SAMPLE DATA
   ================================================== */

-- 1. SCHOOL YEAR
INSERT INTO schoolyear (syear) VALUES ('2025-2026');

-- 2. SEMESTER
INSERT INTO semester (semester) VALUES ('1st Semester');
INSERT INTO semester (semester) VALUES ('2nd Semester');
INSERT INTO semester (semester) VALUES ('Midyear');

-- 3. COLLEGE
INSERT INTO college (college_code, description, status, date_opened, date_closed) 
VALUES ('CISTM', 'College of Information Systems and Technology Management', 'A', TO_DATE('2023-12-12', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO college (college_code, description, status, date_opened, date_closed) 
VALUES ('CE', 'College of Engineering', 'A', TO_DATE('1980-10-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO college (college_code, description, status, date_opened, date_closed) 
VALUES ('PLMBS', 'PLM Business School', 'A', TO_DATE('2000-10-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

-- 4. COURSE
INSERT INTO course (course_code, description, college_code, status, date_opened, date_closed) 
VALUES ('BSCS', 'BS Computer Science', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

-- 5. SUBJECT
INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('ICC 0105', 'Information Management', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('ICC 0101', 'Introduction to Computing', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('ICC 0102', 'Fundamentals of Programming', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('CSC 0212', 'Object Oriented Programming', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('UTS 0003', 'Understanding The Self', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

INSERT INTO subject (subject_code, description, units, curriculum, college_code, status, date_opened, date_closed) 
VALUES ('CSC 0224', 'Operations Research', 3, '2023', 'CISTM', 'A', TO_DATE('2020-01-01', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD'));

-- 6. EMPLOYEE (Francis Atienza)
INSERT INTO employee (
    employee_id, lastname, firstname, middlename, email, gender, cp_num, address, 
    bday, status, emp_type, date_started, date_resigned
) VALUES (
    'EMP001', 'Atienza', 'Francis', 'A', 'francisatienza1973@gmail.com', 'M', '090000001', 'Manila', 
    TO_DATE('1973-01-12', 'YYYY-MM-DD'), 'A', 'Teaching', TO_DATE('2018-08-09', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD')
    
INSERT INTO employee (
    employee_id, lastname, firstname, middlename, email, gender, cp_num, address, 
    bday, status, emp_type, date_started, date_resigned
) VALUES (
    'EMP002', 'Santos', 'Elizabeth', 'A', 'elizabethsantos@gmail.com', 'F', '090000002', 'Manila', 
    TO_DATE('1973-01-12', 'YYYY-MM-DD'), 'A', 'Teaching', TO_DATE('2018-08-09', 'YYYY-MM-DD'), TO_DATE('9999-12-31', 'YYYY-MM-DD')
);

-- 7. STUDENT 1 (Juan Dela Cruz - The Passer)
INSERT INTO student (
    student_no, lastname, firstname, middlename, email, gender, course_code, year_level,
    cp_num, address, bday, status, student_type, date_started, date_graduated
) VALUES (
    '202410001', 'Dela Cruz', 'Juan Miguel', 'Reyes', 'juandelacruz@domain.com', 'M', 'BSCS', 2,
    '09000003', 'Manila', TO_DATE('2000-01-01', 'YYYY-MM-DD'), 'A', 'Regular', TO_DATE('2025-01-01', 'YYYY-MM-DD'), TO_DATE('2029-01-01', 'YYYY-MM-DD')
);

-- STUDENT 2 (Maria Santos - The Failure, needed for your Grade requirement)
INSERT INTO student (
    student_no, lastname, firstname, middlename, email, gender, course_code, year_level,
    cp_num, address, bday, status, student_type, date_started, date_graduated
) VALUES (
    '202410002', 'Santos', 'Maria', 'Cruz', 'mariasantos@domain.com', 'F', 'BSCS', 2,
    '09000004', 'Quezon City', TO_DATE('2001-05-15', 'YYYY-MM-DD'), 'A', 'Regular', TO_DATE('2025-01-01', 'YYYY-MM-DD'), TO_DATE('2029-01-01', 'YYYY-MM-DD')
);

-- 8. SCHEDULE
INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'ICC 0105', 'Sat', '07:00-12:00', 'COMP LAB 3', 'F2F', 1, 'EMP001'
);

INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'ICC 0101', 'Thur', '07:00-12:00', 'COMP LAB 4', 'F2F', 3, 'EMP001'
);

INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'ICC 0102', 'Fri', '07:00-12:00', 'COMP LAB 4', 'F2F', 4, 'EMP001'
);

INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'CSC 0212', 'Mon', '07:00-12:00', 'COMP LAB 3', 'F2F', 2, 'EMP002'
);

INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'UTS 0003', 'Tue', '07:00-12:00', 'GV 306', 'F2F', 3, 'EMP002'
);

INSERT INTO subject_schedule (
    syear, semester, college_code, block_no, subject_code, day, time, room, type, sequence_no, employee_id
) VALUES (
    '2025-2026', '1st Semester', 'CISTM', 'BSCS 2-2', 'CSC 0224', 'Wed', '07:00-12:00', 'GV 307', 'F2F', 4, 'EMP002'
);


-- 9. GRADES
-- Juan Passed (1.00)
INSERT INTO grades (syear, semester, student_no, subject_code, block_no, grade) 
VALUES ('2025-2026', '1st Semester', '202410001', 'ICC 0105', 'BSCS 2-2', '1.00');

-- Maria Failed (5.00)
INSERT INTO grades (syear, semester, student_no, subject_code, block_no, grade) 
VALUES ('2025-2026', '1st Semester', '202410002', 'ICC 0105', 'BSCS 2-2', '5.00');


-- Final Save
COMMIT;