package com.codurance.training.tasks.domain;

public final class TaskIdAlreadyInUse extends DomainError {
    public TaskIdAlreadyInUse(TaskId id) {
        super(String.format("The task ID \"%s\" is already in use.", id));
    }
}
