package com.codurance.training.tasks.domain;

public final class ByProject implements TaskView {
    @Override
    public TaskGroups arrange(TaskBoard board) {
        TaskGroups groups = new TaskGroups();
        board.forEachProject(project ->
                groups.add(new GroupTitle(project.toString()), board.tasks().filter(task -> task.belongsTo(project))));
        return groups;
    }
}
