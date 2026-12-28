--liquibase formatted sql
--changeset ayakovlev:029

ALTER TABLE lesson ADD COLUMN classwork_start_tr text;
ALTER TABLE lesson ADD COLUMN classwork_joint_tr text;
ALTER TABLE lesson ADD COLUMN classwork_end_tr text;
ALTER TABLE lesson ADD COLUMN homework_tr text;
ALTER TABLE lesson ADD COLUMN classwork_start_sol text;
ALTER TABLE lesson ADD COLUMN classwork_end_sol text;
ALTER TABLE lesson ADD COLUMN homework_sol text;