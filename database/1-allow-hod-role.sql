-- STEP 1: run this ONCE, before starting the new backend.
-- Hibernate originally created users.role as a fixed list ('ADMIN','STAFF').
-- This turns it into a normal text column so the new HOD role can be stored.
ALTER TABLE inventory.users MODIFY role VARCHAR(20) NOT NULL;
