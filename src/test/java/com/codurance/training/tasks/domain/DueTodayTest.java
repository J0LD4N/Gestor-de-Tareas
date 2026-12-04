package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DueTodayTest {
    private final Calendar calendar = () -> new Day("2026-12-04");
    private final TaskBoard board = new TaskBoard(() -> new Day("2026-12-04"));

    @Test
    public void onlyPendingTasksDueTodayAreIncluded() {
        board.addProject(new ProjectName("p"));
        board.addProject(new ProjectName("q"));
        board.addTask(new ProjectName("p"), new Description("today"));
        board.addTask(new ProjectName("p"), new Description("tomorrow"));
        board.addTask(new ProjectName("p"), new Description("done"));
        board.addTask(new ProjectName("p"), new Description("no deadline"));
        board.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-04")));
        board.assignDeadline(new TaskId("2"), new Deadline(new Day("2026-12-05")));
        board.assignDeadline(new TaskId("3"), new Deadline(new Day("2026-12-04")));
        board.check(new TaskId("3"));

        assertThat(TextSink.render(board.view(new DueToday(calendar))),
                is("# p\n[ ] 1: today (deadline: 2026-12-04)\n"));
    }
}
