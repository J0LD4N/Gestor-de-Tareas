package com.codurance.training.tasks.domain;

/** Ayudante de test: serializa las tareas a texto plano, en una linea por tarea. */
final class TextSink implements TaskSink, GroupSink {
    private final StringBuilder text = new StringBuilder();

    static String render(TaskGroups groups) {
        TextSink sink = new TextSink();
        groups.writeTo(sink);
        return sink.text.toString();
    }

    @Override
    public void group(GroupTitle title, Tasks tasks) {
        text.append("# ").append(title).append('\n');
        tasks.writeTo(this);
    }

    @Override
    public void task(TaskId id, Description description, Status status, Deadline deadline) {
        text.append(status == Status.DONE ? "[x] " : "[ ] ").append(id).append(": ").append(description)
                .append(deadline.toString().isEmpty() ? "" : " (deadline: " + deadline + ")").append('\n');
    }
}
