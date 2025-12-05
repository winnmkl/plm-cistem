-- H. Subject Schedule
CREATE TABLE subject_schedule (
    syear        VARCHAR(20) NOT NULL,
    semester     VARCHAR(50) NOT NULL,
    college_code VARCHAR(20) NOT NULL,
    block_no     VARCHAR(20) NOT NULL,
    subject_code VARCHAR(20) NOT NULL,
    day          VARCHAR(10),
    time         VARCHAR(30),
    room         VARCHAR(30),
    type         VARCHAR(10),
    sequence_no  NUMBER(2) DEFAULT 1,
    employee_id  VARCHAR(20),
    CONSTRAINT schedule_pk PRIMARY KEY (syear, semester, block_no, subject_code, sequence_no),
    CONSTRAINT sched_syear_fk FOREIGN KEY (syear) REFERENCES schoolyear (syear),
    CONSTRAINT sched_sem_fk FOREIGN KEY (semester) REFERENCES semester (semester),
    CONSTRAINT sched_subj_fk FOREIGN KEY (subject_code) REFERENCES subject (subject_code),
    CONSTRAINT sched_emp_fk FOREIGN KEY (employee_id) REFERENCES employee (employee_id)
);

-- I. Grades
CREATE TABLE grades (
    syear        VARCHAR(20) NOT NULL,
    semester     VARCHAR(50) NOT NULL,
    student_no   VARCHAR(20) NOT NULL,
    subject_code VARCHAR(20) NOT NULL,
    block_no     VARCHAR(20) NOT NULL,
    grade        VARCHAR(10),
    CONSTRAINT grades_pk PRIMARY KEY (syear, semester, student_no, subject_code),
    CONSTRAINT grades_student_fk FOREIGN KEY (student_no) REFERENCES student (student_no),
    CONSTRAINT grades_subj_fk FOREIGN KEY (subject_code) REFERENCES subject (subject_code)
);

COMMIT;