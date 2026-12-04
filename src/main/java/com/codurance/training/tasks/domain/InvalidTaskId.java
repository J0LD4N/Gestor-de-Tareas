package com.codurance.training.tasks.domain;

public final class InvalidTaskId extends DomainError {
    public InvalidTaskId(String text) {
        super(String.format("Invalid task ID \"%s\": use only letters and digits.", text));
    }
}
