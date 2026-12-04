package com.codurance.training.tasks.domain;

/** Eje de extension: cada forma de visualizar las tareas es una implementacion. */
public interface TaskView {
    TaskGroups arrange(TaskBoard board);
}
