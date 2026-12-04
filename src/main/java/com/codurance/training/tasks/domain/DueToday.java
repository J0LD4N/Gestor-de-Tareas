package com.codurance.training.tasks.domain;

/** Vista: tareas pendientes cuya fecha limite es hoy, agrupadas por proyecto (sin proyectos vacios). */
public final class DueToday implements TaskView {
    private final Calendar calendar;

    public DueToday(Calendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public TaskGroups arrange(TaskBoard board) {
        Day today = calendar.today();
        Tasks dueToday = board.tasks().filter(task -> task.isPending() && task.isDueOn(today));
        TaskGroups groups = new TaskGroups();
        board.forEachProject(project -> {
            Tasks projectTasks = dueToday.filter(task -> task.belongsTo(project));
            if (projectTasks.isNotEmpty()) {
                groups.add(new GroupTitle(project.toString()), projectTasks);
            }
        });
        return groups;
    }
}
