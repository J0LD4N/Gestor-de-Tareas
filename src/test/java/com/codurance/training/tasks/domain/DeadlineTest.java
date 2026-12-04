package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class DeadlineTest {
    @Test
    public void taskWithDeadlineIsShownWithIt() {
        TaskBoard board = new TaskBoard(() -> new Day("2026-12-04"));
        board.addProject(new ProjectName("p"));
        board.addTask(new ProjectName("p"), new Description("d"));
        board.assignDeadline(new TaskId("1"), new Deadline(new Day("2026-12-25")));

        assertThat(TextSink.render(board.view(new ByProject())), is("# p\n[ ] 1: d (deadline: 2026-12-25)\n"));
    }

    @Test
    public void noDeadlineGoesAfterAnyDate() {
        assertThat(Deadline.none().compareTo(new Deadline(new Day("2999-01-01"))) > 0, is(true));
        assertThat(new Deadline(new Day("2026-01-01")).compareTo(Deadline.none()) < 0, is(true));
        assertThat(Deadline.none().compareTo(Deadline.none()), is(0));
    }

    @Test
    public void isDueOnlyOnItsOwnDay() {
        Deadline deadline = new Deadline(new Day("2026-12-25"));
        assertThat(deadline.isDueOn(new Day("2026-12-25")), is(true));
        assertThat(deadline.isDueOn(new Day("2026-12-24")), is(false));
        assertThat(Deadline.none().isDueOn(new Day("2026-12-25")), is(false));
    }

    @Test(expected = InvalidDate.class)
    public void impossibleDatesAreRejected() {
        new Day("2026-02-30");
    }

    @Test
    public void daysAreOrderedChronologically() {
        assertThat(new Day("2026-01-02").compareTo(new Day("2026-01-10")) < 0, is(true));
    }
}
