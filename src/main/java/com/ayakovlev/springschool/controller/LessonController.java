package com.ayakovlev.springschool.controller;

import com.ayakovlev.springschool.entity.Lesson;
import com.ayakovlev.springschool.service.AccessService;
import com.ayakovlev.springschool.service.GradeService;
import com.ayakovlev.springschool.service.MarkdownService;
import com.ayakovlev.springschool.service.SubjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class LessonController {

    private final SubjectService subjectService;
    private final MarkdownService markdownService;
    private final GradeService gradeService;
    private final AccessService access;

    @GetMapping("/lesson/{id}")
    public String lesson(@PathVariable Long id, Model model, Authentication authentication) {
        Lesson lesson = subjectService.findLesson(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("lesson", lesson);
        model.addAttribute("subject", lesson.getSubject());
        model.addAttribute("lectureHtml", markdownService.toHtml(lesson.getLecture()));
        model.addAttribute("classworkStartHtml", markdownService.toHtml(lesson.getClassworkStart()));
        model.addAttribute("classworkJointHtml", markdownService.toHtml(lesson.getClassworkJoint()));
        model.addAttribute("classworkEndHtml", markdownService.toHtml(lesson.getClassworkEnd()));
        model.addAttribute("homeworkHtml", markdownService.toHtml(lesson.getHomework()));
        model.addAttribute("enLocale", java.util.Locale.ENGLISH);
        model.addAttribute("isAdmin", authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        model.addAttribute("homeworkDue", subjectService.nextLessonDate(lesson));
        model.addAttribute("prevLesson", subjectService.neighbor(lesson, -1).orElse(null));
        model.addAttribute("nextLesson", subjectService.neighbor(lesson, 1).orElse(null));

        model.addAttribute("gradeCount", subjectService.gradeCount(lesson.getId()));
        model.addAttribute("canEditLesson", access.canEditSubject(authentication, lesson.getSubject().getId()));

        model.addAttribute("classworkStartTrHtml", markdownService.toHtml(lesson.getClassworkStartTr()));
        model.addAttribute("classworkJointTrHtml", markdownService.toHtml(lesson.getClassworkJointTr()));
        model.addAttribute("classworkEndTrHtml", markdownService.toHtml(lesson.getClassworkEndTr()));
        model.addAttribute("homeworkTrHtml", markdownService.toHtml(lesson.getHomeworkTr()));

        if (Boolean.TRUE.equals(model.getAttribute("isAdmin"))) {
            model.addAttribute("students", gradeService.studentsFor(lesson));
            model.addAttribute("grades", gradeService.gradesFor(lesson.getId()));
        }
        if (Boolean.TRUE.equals(model.getAttribute("canEditLesson"))) {
            model.addAttribute("printStudents", gradeService.studentsFor(lesson));
            model.addAttribute("classworkStartSolHtml", markdownService.toHtml(lesson.getClassworkStartSol()));
            model.addAttribute("classworkEndSolHtml", markdownService.toHtml(lesson.getClassworkEndSol()));
            model.addAttribute("homeworkSolHtml", markdownService.toHtml(lesson.getHomeworkSol()));
        }

        return "lesson";
    }

}