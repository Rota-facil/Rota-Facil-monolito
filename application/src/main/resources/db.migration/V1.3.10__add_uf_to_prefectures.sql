ALTER TABLE prefectures_tb
    ADD COLUMN IF NOT EXISTS uf VARCHAR(2);

UPDATE prefectures_tb
SET uf = 'SP'
WHERE uf IS NULL
  AND name = 'São Paulo';
