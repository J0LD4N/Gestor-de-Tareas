package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskBoardTest {
    private final TaskBoard board = new TaskBoard(() -> new Day("2026-12-04"));

    @Test
    public void tasksAreGroupedByProjectInCreationOrder() {
        board.addProject(new ProjectName("secrets"));
        board.addProject(new ProjectName("training"));
        board.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));
        board.addTask(new ProjectName("training"), new Description("Refactor"));
        board.addTask(new ProjectName("secrets"), new Description("Destroy all humans."));

        assertThat(TextSink.render(board.view(new ByProject())), is(
                "# secrets\n[ ] 1: Eat more donuts.\n[ ] 3: Destroy all humans.\n"
                        + "# training\n[ ] 2: Refactor\n"));
    }

    @Test
    public void checkAndUncheckChangeTheStatus() {
        board.addProject(new ProjectName("secrets"));
        board.addTask(new ProjectName("secrets"), new Description("Eat more donuts."));

        board.check(new TaskId("1"));
        assertThat(TextSink.render(board.view(new ByProject())), is("# secrets\n[x] 1: Eat more donuts.\n"));

        board.uncheck(new TaskId("1"));
        assertThat(TextSink.render(board.view(new ByProject())), is("# secrets\n[ ] 1: Eat more donuts.\n"));
    }

    @Test(expected = ProjectNotFound.class)
    public void cannotAddTaskToUnknownProject() {
        board.addTask(new ProjectName("nowhere"), new Description("Something"));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotCheckUnknownTask() {
        board.check(new TaskId("42"));
    }

    @Test
    public void emptyProjectsAreStillListed() {
        board.addProject(new ProjectName("secrets"));
        assertThat(TextSink.render(board.view(new ByProject())), is("# secrets\n"));
    }
}
