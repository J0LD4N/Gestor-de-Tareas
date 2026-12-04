package com.codurance.training.tasks.domain;

public final class Task {
    private final TaskId id;
    private final ProjectName project;
    private final Description description;
    private Status status = Status.PENDING;

    Task(TaskId id, ProjectName project, Description description) {
        this.id = id;
        this.project = project;
        this.description = description;
    }

    public void check() {
        status = Status.DONE;
    }

    public void uncheck() {
        status = Status.PENDING;
    }

    public void writeTo(TaskSink sink) {
        sink.task(id, description, status);
    }

    boolean hasId(TaskId other) {
        return id.equals(other);
    }

    boolean belongsTo(ProjectName other) {
        return project.equals(other);
    }
}
