
USE tas_fa26_v2;

CREATE TABLE IF NOT EXISTS ptobalance (
    employeeid INT UNSIGNED PRIMARY KEY,
    availablehours DECIMAL(7,2) NOT NULL DEFAULT 0,
    FOREIGN KEY (employeeid) REFERENCES employee(id),
    CONSTRAINT chk_pto_balance
        CHECK (availablehours >= 0)
);

CREATE TABLE IF NOT EXISTS timeoffrequest (
    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    employeeid INT UNSIGNED NOT NULL,
    requestdate DATE NOT NULL,
    hours DECIMAL(5,2) NOT NULL,
    type VARCHAR(10) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT chk_timeoff_hours
        CHECK (hours > 0 AND hours <= 24),
    CONSTRAINT chk_timeoff_type
        CHECK (type IN ('PTO', 'VTO')),
    CONSTRAINT chk_timeoff_status
        CHECK (status IN ('PENDING', 'APPROVED', 'DENIED')),
    FOREIGN KEY (employeeid) REFERENCES employee(id)
);
