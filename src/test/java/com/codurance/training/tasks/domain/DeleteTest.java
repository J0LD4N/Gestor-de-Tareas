package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DeleteTest {
    private final TaskBoard board = new TaskBoard(() -> new Day("2026-12-04"));

    @Test
    public void deletedTasksDisappearFromViews() {
        board.addProject(new ProjectName("p"));
        board.addTask(new ProjectName("p"), new Description("one"));
        board.addTask(new ProjectName("p"), new Description("two"));

        board.delete(new TaskId("1"));

        assertThat(TextSink.render(board.view(new ByProject())), is("# p\n[ ] 2: two\n"));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotDeleteTwice() {
        board.addProject(new ProjectName("p"));
        board.addTask(new ProjectName("p"), new Description("one"));
        board.delete(new TaskId("1"));
        board.delete(new TaskId("1"));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotDeleteUnknownTask() {
        board.delete(new TaskId("nope"));
    }
}
