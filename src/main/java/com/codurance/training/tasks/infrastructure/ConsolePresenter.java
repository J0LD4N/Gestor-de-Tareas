package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.GroupSink;
import com.codurance.training.tasks.domain.GroupTitle;
import com.codurance.training.tasks.domain.Status;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskSink;
import com.codurance.training.tasks.domain.Tasks;
import java.io.PrintWriter;

/** Infraestructura: aqui si se permiten primitivos y cadenas para hablar con la consola. */
final class ConsolePresenter implements TaskSink, GroupSink {
    private final PrintWriter out;

    ConsolePresenter(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void group(GroupTitle title, Tasks tasks) {
        out.println(title);
        tasks.writeTo(this);
        out.println();
    }

    @Override
    public void task(TaskId id, Description description, Status status, Deadline deadline) {
        String deadlineText = deadline.toString().isEmpty() ? "" : " (deadline: " + deadline + ")";
        out.printf("    [%c] %s: %s%s%n", status == Status.DONE ? 'x' : ' ', id, description, deadlineText);
    }
}
