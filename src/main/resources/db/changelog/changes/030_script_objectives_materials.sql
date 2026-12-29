--liquibase formatted sql
--changeset ayakovlev:030

ALTER TABLE lesson ADD COLUMN objectives text;
ALTER TABLE lesson ADD COLUMN why_learn text;
ALTER TABLE lesson ADD COLUMN script_warmup text;
ALTER TABLE lesson ADD COLUMN script_hook text;
ALTER TABLE lesson ADD COLUMN script_explain text;
ALTER TABLE lesson ADD COLUMN script_practice text;
ALTER TABLE lesson ADD COLUMN script_conclusion text;
ALTER TABLE lesson ADD COLUMN min_warmup integer;
ALTER TABLE lesson ADD COLUMN min_hook integer;
ALTER TABLE lesson ADD COLUMN min_explain integer;
ALTER TABLE lesson ADD COLUMN min_practice integer;
ALTER TABLE lesson ADD COLUMN min_conclusion integer;

CREATE TABLE material (
                          id bigserial PRIMARY KEY,
                          dcre timestamp NOT NULL DEFAULT now(),
                          dmod timestamp NOT NULL DEFAULT now(),
                          user_cre varchar(100),
                          user_mod varchar(100),
                          url text NOT NULL UNIQUE,
                          comment text
);

CREATE TABLE lesson_material (
                                 id bigserial PRIMARY KEY,
                                 lesson_id bigint NOT NULL REFERENCES lesson (id) ON DELETE CASCADE,
                                 material_id bigint NOT NULL REFERENCES material (id),
                                 comment text,
                                 position integer NOT NULL DEFAULT 0,
                                 UNIQUE (lesson_id, material_id)
);