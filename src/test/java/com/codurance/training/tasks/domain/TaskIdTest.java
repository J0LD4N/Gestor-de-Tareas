package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskIdTest {
    @Test
    public void acceptsLettersAndDigits() {
        assertThat(new TaskId("Task42").toString(), is("Task42"));
    }

    @Test(expected = InvalidTaskId.class)
    public void rejectsSpaces() {
        new TaskId("a b");
    }

    @Test(expected = InvalidTaskId.class)
    public void rejectsSpecialCharacters() {
        new TaskId("a-b");
    }

    @Test(expected = InvalidTaskId.class)
    public void rejectsEmptyIds() {
        new TaskId("");
    }

    @Test(expected = TaskIdAlreadyInUse.class)
    public void boardRejectsDuplicatedIds() {
        TaskBoard board = new TaskBoard(() -> new Day("2026-12-04"));
        board.addProject(new ProjectName("p"));
        board.addTask(new ProjectName("p"), new TaskId("x"), new Description("one"));
        board.addTask(new ProjectName("p"), new TaskId("x"), new Description("two"));
    }
}
