package com.ayakovlev.springschool.controller;

import com.ayakovlev.springschool.dto.FeedbackPeriod;
import com.ayakovlev.springschool.entity.Subject;
import com.ayakovlev.springschool.service.FeedbackPeriodService;
import com.ayakovlev.springschool.service.FeedbackService;
import com.ayakovlev.springschool.service.SubjectService;
import com.ayakovlev.springschool.util.RuDates;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/manage/subject")
public class FeedbackController {

    private final SubjectService subjectService;
    private final FeedbackPeriodService periodService;
    private final FeedbackService feedbackService;

    @GetMapping("/{id}/feedback")
    @PreAuthorize("@access.canEditSubject(authentication, #id)")
    public String feedback(@PathVariable Long id,
                           @RequestParam(required = false) Integer module,
                           @RequestParam(required = false) Integer period,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                           @RequestParam(defaultValue = "false") boolean allTopics,
                           Model model) {
        Subject subject = subjectService.subject(id);
        LocalDate today = LocalDate.now();
        int year = subject.getAcademicYear();
        int mod = module != null ? module : periodService.defaultModule(year, today);
        List<FeedbackPeriod> periods = periodService.periods(mod, year);

        int idx = 1;
        if (period != null) {
            idx = Math.min(Math.max(period, 1), periods.size());
        } else {
            for (FeedbackPeriod p : periods) {
                if (!today.isBefore(p.from()) && !today.isAfter(p.to())) {
                    idx = p.index();
                }
            }
        }
        boolean manual = from != null && to != null && !to.isBefore(from);
        LocalDate start = manual ? from : periods.get(idx - 1).from();
        LocalDate end = manual ? to : periods.get(idx - 1).to();

        model.addAttribute("subject", subject);
        model.addAttribute("module", mod);
        model.addAttribute("moduleCount", periodService.moduleCount());
        model.addAttribute("periods", periods);
        model.addAttribute("period", idx);
        model.addAttribute("manual", manual);
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("rangeLabel", RuDates.range(start, end));
        model.addAttribute("allTopics", allTopics);
        model.addAttribute("items", feedbackService.build(subject, start, end, allTopics));
        return "feedback";
    }
}