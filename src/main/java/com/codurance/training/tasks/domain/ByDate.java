package com.codurance.training.tasks.domain;

/** Vista: tareas agrupadas por su fecha de creacion, de la mas antigua a la mas reciente. */
public final class ByDate implements TaskView {
    @Override
    public TaskGroups arrange(TaskBoard board) {
        return board.tasks().groupedBy(Task::createdOn, day -> new GroupTitle(day.toString()));
    }
}
