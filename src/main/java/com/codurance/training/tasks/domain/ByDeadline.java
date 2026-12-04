package com.codurance.training.tasks.domain;

/** Vista: tareas agrupadas por fecha limite, de la mas proxima a la mas lejana; las que no tienen, al final. */
public final class ByDeadline implements TaskView {
    @Override
    public TaskGroups arrange(TaskBoard board) {
        return board.tasks().groupedBy(Task::deadline, Deadline::asTitle);
    }
}
