--liquibase formatted sql
--changeset ayakovlev:028

ALTER TABLE student ADD COLUMN gender char(1) CHECK (gender IN ('m', 'f'));

UPDATE student_grade g SET kind = v.kind
FROM (VALUES
    ('classwork_start', 'Independent work (start)'),
    ('classwork_start', 'Самостоятельная (начало)'),
    ('classwork_end', 'Independent work (end)'),
    ('classwork_end', 'Самостоятельная (конец)'),
    ('homework', 'Homework'),
    ('homework', 'Домашняя работа'),
    ('board', 'Board work'),
    ('board', 'Работа у доски'),
    ('test', 'Test'),
    ('test', 'Контрольная'),
    ('retake', 'Retake'),
    ('retake', 'Пересдача')
) AS v(kind, prefix)
WHERE g.kind IS NULL
  AND (g.comment = v.prefix OR g.comment LIKE v.prefix || ': %');