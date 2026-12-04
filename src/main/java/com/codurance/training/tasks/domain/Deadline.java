package com.codurance.training.tasks.domain;

import java.util.Objects;

/** Fecha limite opcional de una tarea. {@link #none()} representa "sin fecha limite". */
public final class Deadline implements Comparable<Deadline> {
    private static final Deadline NONE = new Deadline();

    private final Day day;

    private Deadline() {
        this.day = null;
    }

    public Deadline(Day day) {
        this.day = Objects.requireNonNull(day);
    }

    public static Deadline none() {
        return NONE;
    }

    GroupTitle asTitle() {
        return new GroupTitle(day == null ? "No deadline" : day.toString());
    }

    boolean isDueOn(Day other) {
        return day != null && day.equals(other);
    }

    /** Las tareas sin fecha limite van siempre al final. */
    @Override
    public int compareTo(Deadline other) {
        if (day == null) {
            return other.day == null ? 0 : 1;
        }
        return other.day == null ? -1 : day.compareTo(other.day);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Deadline && Objects.equals(day, ((Deadline) other).day);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day);
    }

    /** Cadena vacia cuando no hay fecha limite. */
    @Override
    public String toString() {
        return day == null ? "" : day.toString();
    }
}
