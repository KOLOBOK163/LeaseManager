
CREATE TABLE IF NOT EXISTS contract_number_sequences (
    year INT PRIMARY KEY,
    last_number INT NOT NULL DEFAULT 0
);

INSERT INTO contract_number_sequences (year, last_number)
SELECT split_part(c.contract_number, '-', 2)::INT,
       MAX(split_part(c.contract_number, '-', 3)::INT)
FROM contracts c
WHERE c.contract_number ~ '^ЛД-[0-9]{4}-[0-9]+$'
GROUP BY split_part(c.contract_number, '-', 2)
ON CONFLICT (year) DO NOTHING;