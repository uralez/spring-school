--liquibase formatted sql
--changeset ayakovlev:027

CREATE TEMP TABLE shift ON COMMIT DROP AS
SELECT id AS old_id,
       nextval('timetable_id_seq') AS new_id,
       CASE WHEN start_time = '16:45' THEN time '16:55' ELSE time '14:00' END AS new_start
FROM timetable
WHERE valid_to IS NULL AND valid_from < DATE '2026-11-23'
  AND (start_time = '16:45'
       OR (subject_name = 'Алгебра' AND start_time = '14:55' AND day_of_week IN (1, 5)));

INSERT INTO timetable (id, day_of_week, start_time, classroom, subject_name, valid_from, valid_to, subject_id)
SELECT s.new_id, t.day_of_week, s.new_start, t.classroom, t.subject_name, DATE '2026-11-23', NULL, t.subject_id
FROM timetable t JOIN shift s ON s.old_id = t.id;

INSERT INTO lesson_groups (lesson_id, class_name)
SELECT s.new_id, g.class_name FROM lesson_groups g JOIN shift s ON s.old_id = g.lesson_id;

UPDATE timetable SET valid_to = DATE '2026-11-22' WHERE id IN (SELECT old_id FROM shift);

UPDATE lesson_slot s SET start_time = t.start_time, end_time = t.start_time + interval '45 minutes'
FROM (
    SELECT DISTINCT ON (s2.id) s2.id AS slot_id, tt.start_time
    FROM lesson_slot s2
    JOIN academic_calendar c ON c.calendar_date = s2.slot_date
    JOIN timetable tt ON tt.subject_id = s2.subject_id
      AND tt.day_of_week = c.day_of_week
      AND s2.slot_date >= tt.valid_from
      AND (tt.valid_to IS NULL OR s2.slot_date <= tt.valid_to)
    WHERE s2.slot_date >= DATE '2026-11-23'
    ORDER BY s2.id, tt.start_time
) t
WHERE s.id = t.slot_id;