-- Migrate patrimony snapshot date and patrimony audit columns from DATE to TIMESTAMP WITH TIME ZONE

ALTER TABLE patrimonies
    ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at::timestamptz,
    ALTER COLUMN updated_at TYPE TIMESTAMP WITH TIME ZONE USING updated_at::timestamptz;
