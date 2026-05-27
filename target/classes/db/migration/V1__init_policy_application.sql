CREATE TABLE IF NOT EXISTS product (
    code VARCHAR(20) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    min_insured_age INT NOT NULL,
    max_insured_age INT NOT NULL,
    min_sum_insured DECIMAL(15, 2) NOT NULL,
    max_sum_insured DECIMAL(15, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS policy_application (
    application_id VARCHAR(32) PRIMARY KEY,
    applicant_id_no VARCHAR(20) NOT NULL,
    applicant_name VARCHAR(100) NOT NULL,
    applicant_gender VARCHAR(10) NOT NULL,
    applicant_birthdate DATE NOT NULL,
    relationship_to_insured VARCHAR(20) NOT NULL,
    insured_id_no VARCHAR(20) NOT NULL,
    product_code VARCHAR(20) NOT NULL,
    sum_insured DECIMAL(15, 2) NOT NULL,
    annual_premium DECIMAL(15, 2) NOT NULL,
    application_status VARCHAR(20) NOT NULL,
    submission_time TIMESTAMP NOT NULL,
    created_by VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_policy_application_product FOREIGN KEY (product_code) REFERENCES product(code),
    INDEX idx_policy_application_duplicate (applicant_id_no, insured_id_no, product_code, application_status)
);

CREATE TABLE IF NOT EXISTS insured_person (
    insured_id VARCHAR(32) PRIMARY KEY,
    application_id VARCHAR(32) NOT NULL,
    insured_id_no VARCHAR(20) NOT NULL,
    insured_name VARCHAR(100) NOT NULL,
    insured_gender VARCHAR(10) NOT NULL,
    insured_birthdate DATE NOT NULL,
    contact_phone VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_insured_person_application FOREIGN KEY (application_id) REFERENCES policy_application(application_id),
    UNIQUE KEY uk_insured_person_application (application_id)
);

INSERT INTO product (code, name, min_insured_age, max_insured_age, min_sum_insured, max_sum_insured)
SELECT *
FROM (
    SELECT 'LIFE001', '樂活終身壽險', 18, 65, 300000.00, 5000000.00
    UNION ALL
    SELECT 'LIFE002', '安心定期壽險', 20, 70, 500000.00, 10000000.00
    UNION ALL
    SELECT 'LIFE003', '富裕增額壽險', 25, 60, 1000000.00, 8000000.00
) AS seed_data
WHERE NOT EXISTS (
    SELECT 1
    FROM product
    WHERE product.code IN ('LIFE001', 'LIFE002', 'LIFE003')
);