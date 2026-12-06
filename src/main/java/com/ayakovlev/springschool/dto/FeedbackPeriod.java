package com.ayakovlev.springschool.dto;

import com.ayakovlev.springschool.util.RuDates;

import java.time.LocalDate;

public record FeedbackPeriod(int moduleNumber, int index, LocalDate from, LocalDate to) {

    public String label() {
        return RuDates.range(from, to);
    }
}