package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ViewsTest {
    private String currentDay = "2026-12-01";
    private final TaskBoard board = new TaskBoard(() -> new Day(currentDay));

    private void givenTasks() {
        board.addProject(new ProjectName("a"));
        board.addProject(new ProjectName("b"));
        board.addTask(new ProjectName("a"), new Description("one"));
        currentDay = "2026-11-30";
        board.addTask(new ProjectName("b"), new Description("two"));
        board.addTask(new ProjectName("a"), new Description("three"));
        board.assignDeadline(new TaskId("3"), new Deadline(new Day("2026-12-31")));
        board.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-05")));
    }

    @Test
    public void byProjectFollowsProjectCreationOrder() {
        givenTasks();
        assertThat(TextSink.render(board.view(new ByProject())), is(
                "# a\n[ ] 1: one (deadline: 2026-12-05)\n[ ] 3: three (deadline: 2026-12-31)\n# b\n[ ] 2: two\n"));
    }

    @Test
    public void byDateOrdersFromOldestToNewest() {
        givenTasks();
        assertThat(TextSink.render(board.view(new ByDate())), is(
                "# 2026-11-30\n[ ] 2: two\n[ ] 3: three (deadline: 2026-12-31)\n"
                        + "# 2026-12-01\n[ ] 1: one (deadline: 2026-12-05)\n"));
    }

    @Test
    public void byDeadlineOrdersByDeadlineWithUndatedLast() {
        givenTasks();
        assertThat(TextSink.render(board.view(new ByDeadline())), is(
                "# 2026-12-05\n[ ] 1: one (deadline: 2026-12-05)\n"
                        + "# 2026-12-31\n[ ] 3: three (deadline: 2026-12-31)\n"
                        + "# No deadline\n[ ] 2: two\n"));
    }

    @Test
    public void viewsOfAnEmptyBoardAreEmpty() {
        assertThat(TextSink.render(board.view(new ByDate())), is(""));
        assertThat(TextSink.render(board.view(new ByDeadline())), is(""));
    }
}
