package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;
import java.time.LocalDate;

public final class SystemCalendar implements Calendar {
    @Override
    public Day today() {
        return new Day(LocalDate.now());
    }
}
