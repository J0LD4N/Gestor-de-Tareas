package com.codurance.training.tasks.domain;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Consumer;

public final class TaskBoard {
    private final Set<ProjectName> projects = new LinkedHashSet<>();
    private final Tasks tasks = new Tasks();
    private final Calendar calendar;
    private long lastId = 0;

    public TaskBoard(Calendar calendar) {
        this.calendar = calendar;
    }

    public void addProject(ProjectName name) {
        projects.add(name);
    }

    public void addTask(ProjectName project, Description description) {
        addTask(project, nextFreeId(), description);
    }

    public void addTask(ProjectName project, TaskId id, Description description) {
        requireProject(project);
        if (tasks.contains(id)) {
            throw new TaskIdAlreadyInUse(id);
        }
        tasks.add(new Task(id, project, description, calendar.today()));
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

    public void delete(TaskId id) {
        tasks.remove(tasks.find(id));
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

    /** Los identificadores automaticos son secuenciales y saltan los que el usuario ya haya elegido. */
    private TaskId nextFreeId() {
        TaskId candidate;
        do {
            candidate = new TaskId(String.valueOf(++lastId));
        } while (tasks.contains(candidate));
        return candidate;
    }
}
