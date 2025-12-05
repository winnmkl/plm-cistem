-- D. Course (Linked to College)
CREATE TABLE course (
    course_code  VARCHAR(20) NOT NULL,
    description  VARCHAR(200),
    college_code VARCHAR(20) NOT NULL,
    date_opened  DATE,
    date_closed  DATE,
    status       VARCHAR(1) DEFAULT 'A',
    CONSTRAINT course_pk PRIMARY KEY (course_code),
    CONSTRAINT course_college_fk FOREIGN KEY (college_code) REFERENCES college (college_code)
);

-- E. Subject (Linked to College)
CREATE TABLE subject (
    subject_code VARCHAR(20) NOT NULL,
    description  VARCHAR(200),
    units        NUMBER DEFAULT 3,
    curriculum   VARCHAR(20),
    college_code VARCHAR(20) NOT NULL,
    status       VARCHAR(1) DEFAULT 'A',
    date_opened  DATE,
    date_closed  DATE,
    CONSTRAINT subject_pk PRIMARY KEY (subject_code),
    CONSTRAINT subject_college_fk FOREIGN KEY (college_code) REFERENCES college (college_code)
);

-- F. Employee (Teachers)
CREATE TABLE employee (
    employee_id   VARCHAR(20) NOT NULL,
    lastname      VARCHAR(50) NOT NULL,
    firstname     VARCHAR(50) NOT NULL,
    middlename    VARCHAR(50),
    email         VARCHAR(50),
    gender        VARCHAR(10),
    cp_num        VARCHAR(20),
    address       VARCHAR(200),
    bday          DATE,
    status        VARCHAR(1) DEFAULT 'A',
    emp_type      VARCHAR(20),
    date_started  DATE,
    date_resigned DATE,
    CONSTRAINT employee_pk PRIMARY KEY (employee_id)
);

-- G. Student (Linked to Course)
CREATE TABLE student (
    student_no     VARCHAR(20) NOT NULL,
    lastname       VARCHAR(50) NOT NULL,
    firstname      VARCHAR(50) NOT NULL,
    middlename     VARCHAR(50),
    email          VARCHAR(50),
    gender         VARCHAR(10),
    course_code    VARCHAR(20) NOT NULL,
    year_level     NUMBER(1),
    cp_num         VARCHAR(20),
    address        VARCHAR(200),
    bday           DATE,
    status         VARCHAR(1) DEFAULT 'A',
    student_type   VARCHAR(20),
    date_started   DATE,
    date_graduated DATE,
    CONSTRAINT student_pk PRIMARY KEY (student_no),
    CONSTRAINT student_course_fk FOREIGN KEY (course_code) REFERENCES course (course_code)
);

COMMIT;