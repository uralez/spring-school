package com.ayakovlev.springschool.service;

import com.ayakovlev.springschool.entity.*;
import com.ayakovlev.springschool.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReflowService {

    private final SubjectRepository subjectRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final CalendarDayRepository calendarDayRepository;
    private final LessonRepository lessonRepository;
    private final LessonSlotRepository lessonSlotRepository;
    private final StudentGradeRepository studentGradeRepository;

    private record Diff(Map<LocalDate, TimetableEntry> missing, List<LessonSlot> extra) {
    }

    private Diff diff(Subject subject) {
        List<TimetableEntry> timetable = timetableEntryRepository.findBySubjectIdOrderByStartTime(subject.getId());
        if (timetable.isEmpty()) {
            return null;
        }
        int year = subject.getAcademicYear();
        Map<LocalDate, TimetableEntry> available = new TreeMap<>();
        for (CalendarDay day : calendarDayRepository
                .findByCalendarDateBetween(LocalDate.of(year, 9, 1), LocalDate.of(year + 1, 8, 31))) {
            if (!"working".equals(day.getDayType())) {
                continue;
            }
            LocalDate date = day.getCalendarDate();
            for (TimetableEntry entry : timetable) {
                boolean active = entry.getDayOfWeek().equals(day.getDayOfWeek())
                        && !entry.getValidFrom().isAfter(date)
                        && (entry.getValidTo() == null || !entry.getValidTo().isBefore(date));
                if (active) {
                    available.putIfAbsent(date, entry);
                }
            }
        }

        Set<Long> graded = studentGradeRepository.gradedLessonIds(subject.getId());
        Set<Long> gradedSlots = new HashSet<>();
        for (Lesson l : lessonRepository.findBySubjectIdOrderByLessonNumber(subject.getId())) {
            if (l.getSlot() != null && graded.contains(l.getId())) {
                gradedSlots.add(l.getSlot().getId());
            }
        }

        Map<LocalDate, TimetableEntry> missing = new TreeMap<>(available);
        List<LessonSlot> extra = new ArrayList<>();
        for (LessonSlot s : lessonSlotRepository.findBySubjectIdOrderBySlotNumber(subject.getId())) {
            missing.remove(s.getSlotDate());
            if (!available.containsKey(s.getSlotDate()) && !gradedSlots.contains(s.getId())) {
                extra.add(s);
            }
        }
        return new Diff(missing, extra);
    }

    @Transactional(readOnly = true)
    public boolean needsReflow(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId).orElseThrow();
        Diff diff = diff(subject);
        if (diff == null || diff.missing().isEmpty() && diff.extra().isEmpty()) {
            return false;
        }
        log.warn("Reflow needed, subject id={}. Missing dates: {}. Dates to remove: {}",
                subjectId, diff.missing().keySet(),
                diff.extra().stream().map(LessonSlot::getSlotDate).toList());
        return true;
    }

    @Transactional
    public void reflow(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId).orElseThrow();
        Diff diff = diff(subject);
        if (diff == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }

        for (Lesson l : lessonRepository.findBySubjectIdOrderByLessonNumber(subjectId)) {
            if (l.getSlot() != null && diff.extra().contains(l.getSlot())) {
                l.setSlot(null);
            }
        }
        lessonRepository.flush();
        lessonSlotRepository.deleteAll(diff.extra());
        lessonSlotRepository.flush();

        int temp = 900000;
        for (Map.Entry<LocalDate, TimetableEntry> missing : diff.missing().entrySet()) {
            LessonSlot s = new LessonSlot();
            s.setSubject(subject);
            s.setSlotDate(missing.getKey());
            s.setStartTime(missing.getValue().getStartTime());
            s.setEndTime(missing.getValue().getStartTime().plusMinutes(45));
            s.setSlotNumber(++temp);
            lessonSlotRepository.save(s);

            Lesson l = new Lesson();
            l.setSubject(subject);
            l.setLessonType("lesson");
            l.setSlot(s);
            l.setLessonNumber(temp);
            lessonRepository.save(l);
        }

        lessonRepository.renumberStep1(subjectId);
        lessonRepository.renumberStep2(subjectId);
        lessonSlotRepository.renumberStep1(subjectId);
        lessonSlotRepository.renumberStep2(subjectId);
    }
}
