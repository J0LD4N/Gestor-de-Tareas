package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/** Objeto de valor: un dia del calendario (sin hora). */
public final class Day implements Comparable<Day> {
    private final LocalDate value;

    public Day(LocalDate value) {
        this.value = value;
    }

    /** Formato ISO: yyyy-MM-dd. */
    public Day(String text) {
        try {
            this.value = LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new InvalidDate(text);
        }
    }

    @Override
    public int compareTo(Day other) {
        return value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Day && value.equals(((Day) other).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
