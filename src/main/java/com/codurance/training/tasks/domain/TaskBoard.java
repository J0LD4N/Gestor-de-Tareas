package com.codurance.training.tasks.domain;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

public final class TaskBoard {
    private final Set<ProjectName> projects = new LinkedHashSet<>();
    private final Tasks tasks = new Tasks();
    private long lastId = 0;

    public void addProject(ProjectName name) {
        projects.add(name);
    }

    public void addTask(ProjectName project, Description description) {
        requireProject(project);
        tasks.add(new Task(nextId(), project, description));
    }

    public void check(TaskId id) {
        tasks.find(id).check();
    }

    public void uncheck(TaskId id) {
        tasks.find(id).uncheck();
    }

    public void assignDeadline(TaskId id, Deadline deadline) {
        tasks.find(id).assignDeadline(deadline);
    }

    public TaskGroups view(TaskView view) {
        return view.arrange(this);
    }

    Tasks tasks() {
        return tasks;
    }

    void forEachProject(Consumer<ProjectName> action) {
        projects.forEach(action);
    }

    private void requireProject(ProjectName project) {
        if (!projects.contains(project)) {
            throw new ProjectNotFound(project);
        }
    }

    private TaskId nextId() {
        return new TaskId(String.valueOf(++lastId));
    }
}
