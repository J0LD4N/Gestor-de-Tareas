package com.codurance.training.tasks.domain;

public final class Task {
    private final TaskId id;
    private final ProjectName project;
    private final Description description;
    private final Day createdOn;
    private Status status = Status.PENDING;
    private Deadline deadline = Deadline.none();

    Task(TaskId id, ProjectName project, Description description, Day createdOn) {
        this.id = id;
        this.project = project;
        this.description = description;
        this.createdOn = createdOn;
    }

    public void check() {
        status = Status.DONE;
    }

    public void uncheck() {
        status = Status.PENDING;
    }

    public void assignDeadline(Deadline newDeadline) {
        deadline = newDeadline;
    }

    public void writeTo(TaskSink sink) {
        sink.task(id, description, status, deadline);
    }

    boolean hasId(TaskId other) {
        return id.equals(other);
    }

    Day createdOn() {
        return createdOn;
    }

    Deadline deadline() {
        return deadline;
    }

    boolean isPending() {
        return status == Status.PENDING;
    }

    boolean isDueOn(Day day) {
        return deadline.isDueOn(day);
    }

    boolean belongsTo(ProjectName other) {
        return project.equals(other);
    }
}
