-- A. School Year
CREATE TABLE schoolyear (
    syear VARCHAR(20) NOT NULL,
    CONSTRAINT syear_pk PRIMARY KEY (syear)
);

-- B. Semester
CREATE TABLE semester (
    semester VARCHAR(50) NOT NULL,
    CONSTRAINT semester_pk PRIMARY KEY (semester)
);

-- C. College
CREATE TABLE college (
    college_code VARCHAR(20) NOT NULL,
    description  VARCHAR(200),
    date_opened  DATE,
    date_closed  DATE,
    status       VARCHAR(1) DEFAULT 'A',
    CONSTRAINT college_pk PRIMARY KEY (college_code)
);



COMMIT;