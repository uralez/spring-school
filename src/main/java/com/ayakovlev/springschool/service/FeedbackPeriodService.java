package com.ayakovlev.springschool.service;

import com.ayakovlev.springschool.dto.FeedbackPeriod;
import com.ayakovlev.springschool.entity.AcademicModule;
import com.ayakovlev.springschool.repository.AcademicModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackPeriodService {

    private final AcademicModuleRepository moduleRepository;

    @Transactional(readOnly = true)
    public List<FeedbackPeriod> periods(int moduleNumber, int academicYear) {
        AcademicModule m = moduleRepository.findById(moduleNumber).orElseThrow();
        long shift = academicYear - 2026L;
        LocalDate start = m.getStartDate().plusYears(shift);
        LocalDate end = m.getEndDate().plusYears(shift);
        LocalDate monday = start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        int weeks = (int) (java.time.temporal.ChronoUnit.DAYS.between(monday, end) / 7) + 1;
        int[] sizes = split(weeks);
        List<FeedbackPeriod> result = new ArrayList<>();
        LocalDate from = start;
        int used = 0;
        for (int i = 0; i < sizes.length; i++) {
            used += sizes[i];
            LocalDate to = i == sizes.length - 1 ? end : monday.plusWeeks(used).minusDays(1);
            result.add(new FeedbackPeriod(moduleNumber, i + 1, from, to));
            from = to.plusDays(1);
        }
        return result;
    }

    private int[] split(int weeks) {
        if (weeks >= 6) {
            int a = 2;
            int b = 2;
            return new int[]{a, b, weeks - a - b};
        }
        if (weeks == 5) {
            return new int[]{2, 2, 1};
        }
        if (weeks == 4) {
            return new int[]{2, 1, 1};
        }
        if (weeks == 3) {
            return new int[]{1, 1, 1};
        }
        return new int[]{weeks};
    }

    @Transactional(readOnly = true)
    public int defaultModule(int academicYear, LocalDate today) {
        long shift = academicYear - 2026L;
        for (AcademicModule m : moduleRepository.findAll(Sort.by("moduleNumber"))) {
            if (!today.isBefore(m.getStartDate().plusYears(shift))
                    && !today.isAfter(m.getEndDate().plusYears(shift))) {
                return m.getModuleNumber();
            }
        }
        return 1;
    }

    @Transactional(readOnly = true)
    public int moduleCount() {
        return (int) moduleRepository.count();
    }
}