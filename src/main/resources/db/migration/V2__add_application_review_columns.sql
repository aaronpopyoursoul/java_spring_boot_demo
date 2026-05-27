ALTER TABLE policy_application
    ADD COLUMN review_time TIMESTAMP NULL,
    ADD COLUMN reviewed_by VARCHAR(50) NULL,
    ADD COLUMN rejection_reason VARCHAR(500) NULL;