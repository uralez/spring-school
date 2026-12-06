package com.ayakovlev.springschool.service;

import com.ayakovlev.springschool.entity.*;
import com.ayakovlev.springschool.repository.GroupMembershipRepository;
import com.ayakovlev.springschool.repository.LessonRepository;
import com.ayakovlev.springschool.repository.StudentGradeRepository;
import com.ayakovlev.springschool.util.RuDates;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    public record StudentFeedback(Long studentId, String name, String text) {
    }

    private static final List<String> TOPIC_KINDS = Arrays.asList("classwork_start", "classwork_end", "board");
    private static final List<String> KNOWN_KINDS =
            Arrays.asList("classwork_start", "classwork_end", "board", "homework", "test", "retake");
    private static final String[] PREFIXES = {
            "Independent work (start)", "Самостоятельная (начало)",
            "Independent work (end)", "Самостоятельная (конец)",
            "Homework", "Домашняя работа", "Board work", "Работа у доски",
            "Test", "Контрольная", "Retake", "Пересдача"};

    private final LessonRepository lessonRepository;
    private final StudentGradeRepository studentGradeRepository;
    private final GroupMembershipRepository groupMembershipRepository;

    @Transactional(readOnly = true)
    public List<StudentFeedback> build(Subject subject, LocalDate from, LocalDate to, boolean allTopics) {
        List<Lesson> lessons = lessonRepository.findBySubjectIdOrderByLessonNumber(subject.getId()).stream()
                .filter(l -> l.getPlannedDate() != null
                        && !l.getPlannedDate().isBefore(from) && !l.getPlannedDate().isAfter(to))
                .sorted(Comparator.comparing(Lesson::getPlannedDate).thenComparing(Lesson::getLessonNumber))
                .toList();
        Set<Long> lessonIds = lessons.stream().map(Lesson::getId).collect(Collectors.toSet());
        Set<String> groups = subject.getClasses().stream().map(SchoolClass::getClassName).collect(Collectors.toSet());
        List<Student> students = groupMembershipRepository
                .findByGroupNameInAndActiveTrueOrderByStudentUserFullName(groups).stream()
                .map(GroupMembership::getStudent).distinct().toList();
        Map<Long, List<StudentGrade>> gradesByStudent = studentGradeRepository
                .findByLessonSubjectIdOrderByDcre(subject.getId()).stream()
                .filter(g -> lessonIds.contains(g.getLesson().getId()))
                .collect(Collectors.groupingBy(g -> g.getStudent().getId()));
        String header = "период " + RuDates.range(from, to) + ":";

        List<StudentFeedback> result = new ArrayList<>();
        for (Student s : students) {
            List<StudentGrade> grades = gradesByStudent.getOrDefault(s.getId(), List.of());
            result.add(new StudentFeedback(s.getId(), s.getUser().getFullName(),
                    text(header, s, lessons, grades, allTopics)));
        }
        return result;
    }

    private String text(String header, Student student, List<Lesson> lessons,
                        List<StudentGrade> grades, boolean allTopics) {
        StringBuilder sb = new StringBuilder(header).append('\n');
        Map<Long, List<StudentGrade>> byLesson = grades.stream()
                .collect(Collectors.groupingBy(g -> g.getLesson().getId()));

        for (Lesson l : lessons) {
            List<StudentGrade> own = byLesson.getOrDefault(l.getId(), List.of()).stream()
                    .filter(g -> TOPIC_KINDS.contains(g.getKind()))
                    .sorted(Comparator.comparingInt((StudentGrade g) -> TOPIC_KINDS.indexOf(g.getKind())))
                    .toList();
            if (!own.isEmpty()) {
                sb.append(title(l)).append(": ")
                        .append(own.stream().map(g -> label(g.getKind()) + " - " + gradeText(g))
                                .collect(Collectors.joining(", ")))
                        .append(";\n");
            } else if (allTopics && "lesson".equals(l.getLessonType())
                    && l.getTopic() != null && !l.getTopic().isBlank()) {
                sb.append(title(l)).append(": нет оценок;\n");
            }
        }

        List<Lesson> hwLessons = lessons.stream()
                .filter(l -> l.getHomework() != null && !l.getHomework().isBlank()).toList();
        List<StudentGrade> hw = grades.stream().filter(g -> "homework".equals(g.getKind())).toList();
        Set<Long> doneLessons = hw.stream().map(g -> g.getLesson().getId()).collect(Collectors.toSet());
        sb.append(homeworkText(student, hwLessons.size(), hw)).append('\n');
        List<String> missing = hwLessons.stream().filter(l -> !doneLessons.contains(l.getId()))
                .map(this::title).toList();
        if (!missing.isEmpty()) {
            sb.append("Не сделаны домашние задания по темам: ").append(String.join(", ", missing)).append(";\n");
        }

        List<String> tests = grades.stream()
                .filter(g -> "test".equals(g.getKind()) || "retake".equals(g.getKind()))
                .map(g -> ("test".equals(g.getKind()) ? "Модульный тест" : "пересдача") + " - " + gradeText(g))
                .toList();
        if (!tests.isEmpty()) {
            sb.append(String.join(", ", tests)).append(";\n");
        }

        List<String> others = grades.stream().filter(g -> !KNOWN_KINDS.contains(g.getKind()))
                .map(this::gradeText).toList();
        if (!others.isEmpty()) {
            sb.append("Другое: ").append(String.join(", ", others)).append(";\n");
        }
        return sb.toString().trim();
    }

    private String homeworkText(Student student, int total, List<StudentGrade> hw) {
        String name = student.getUser().getFullName();
        String gender = student.getGender();
        int done = hw.size();
        if (done == 0 && total == 0) {
            return "Домашних заданий в этот период не было;";
        }
        if (done == 0) {
            if ("m".equals(gender)) {
                return "За этот период " + name + " не выполнил ни одного домашнего задания из " + total + ";";
            }
            if ("f".equals(gender)) {
                return "За этот период " + name + " не выполнила ни одного домашнего задания из " + total + ";";
            }
            return "Домашних заданий за период: 0 из " + total + ";";
        }
        int avg = (int) Math.round(hw.stream().mapToInt(StudentGrade::getScore).average().orElse(0));
        String list = hw.stream().map(this::gradeText).collect(Collectors.joining(", "));
        String count = done + " " + plural(done, "домашнее задание", "домашних задания", "домашних заданий");
        if ("m".equals(gender)) {
            return "За этот период " + name + " выполнил " + count + " из " + total
                    + " в среднем на " + avg + "% (" + list + ");";
        }
        if ("f".equals(gender)) {
            return "За этот период " + name + " выполнила " + count + " из " + total
                    + " в среднем на " + avg + "% (" + list + ");";
        }
        return "Домашних заданий за период: " + done + " из " + total
                + ", в среднем на " + avg + "% (" + list + ");";
    }

    private String title(Lesson l) {
        return l.getTopic() != null && !l.getTopic().isBlank() ? l.getTopic() : RuDates.day(l.getPlannedDate());
    }

    private String gradeText(StudentGrade g) {
        String comment = stripPrefix(g.getComment());
        return g.getScore() + "%" + (comment.isEmpty() ? "" : " «" + comment + "»");
    }

    private static String label(String kind) {
        return switch (kind) {
            case "classwork_start" -> "самостоятельная работа - начало";
            case "classwork_end" -> "самостоятельная работа - конец";
            case "board" -> "работа у доски";
            default -> "другое";
        };
    }

    private static String stripPrefix(String comment) {
        if (comment == null) {
            return "";
        }
        String text = comment.trim();
        for (String p : PREFIXES) {
            if (text.equals(p)) {
                return "";
            }
            if (text.startsWith(p + ": ")) {
                return text.substring(p.length() + 2).trim();
            }
        }
        return text;
    }

    private static String plural(int n, String one, String few, String many) {
        int m100 = n % 100;
        int m10 = n % 10;
        if (m100 >= 11 && m100 <= 14) {
            return many;
        }
        if (m10 == 1) {
            return one;
        }
        if (m10 >= 2 && m10 <= 4) {
            return few;
        }
        return many;
    }
}