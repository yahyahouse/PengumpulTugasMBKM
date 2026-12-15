-- Free-text columns were created by Hibernate as varchar(255), so longer reports and notes failed to save.
-- Existing databases are widened here. On a fresh database the tables do not exist yet:
-- the statements are skipped and Hibernate (ddl-auto=update) creates them with TEXT columns.
ALTER TABLE IF EXISTS laporan ALTER COLUMN laporan TYPE TEXT;
ALTER TABLE IF EXISTS laporan ALTER COLUMN catatan TYPE TEXT;
ALTER TABLE IF EXISTS tugas_akhir ALTER COLUMN catatan TYPE TEXT;
