ALTER TABLE bank_registers
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'Active';

UPDATE bank_registers
SET status = CASE
    WHEN is_active = TRUE THEN 'Active'
    ELSE 'UnActive'
END;

ALTER TABLE bank_registers
    DROP COLUMN IF EXISTS is_active;
