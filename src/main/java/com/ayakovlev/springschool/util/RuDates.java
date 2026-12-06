package com.ayakovlev.springschool.util;

import java.time.LocalDate;
import java.util.Locale;

public final class RuDates {

    private static final String[] MONTHS = {"января", "февраля", "марта", "апреля", "мая", "июня",
            "июля", "августа", "сентября", "октября", "ноября", "декабря"};

    private RuDates() {
    }

    public static String day(LocalDate d) {
        return d.getDayOfMonth() + " " + MONTHS[d.getMonthValue() - 1];
    }

    public static String range(LocalDate a, LocalDate b) {
        if (a.getYear() == b.getYear() && a.getMonth() == b.getMonth()) {
            return String.format(Locale.ROOT, "%02d-%02d %s", a.getDayOfMonth(), b.getDayOfMonth(),
                    MONTHS[a.getMonthValue() - 1]);
        }
        return String.format(Locale.ROOT, "%02d %s-%02d %s", a.getDayOfMonth(), MONTHS[a.getMonthValue() - 1],
                b.getDayOfMonth(), MONTHS[b.getMonthValue() - 1]);
    }
}