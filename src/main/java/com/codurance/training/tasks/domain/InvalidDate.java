package com.codurance.training.tasks.domain;

public final class InvalidDate extends DomainError {
    public InvalidDate(String text) {
        super(String.format("Invalid date \"%s\": use the format yyyy-MM-dd.", text));
    }
}
