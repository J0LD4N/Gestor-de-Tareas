package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import com.codurance.training.tasks.domain.Day;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Pruebas de sistema: entrada/salida por consola.
 * Cada comando produce un prompt "> " seguido de su salida; la sesion termina con "quit".
 */
public final class ApplicationTest {
    private static final String PROMPT = "> ";

    @Test
    public void showWithoutProjectsPrintsNothing() {
        assertThat(session("show"), is(PROMPT + PROMPT));
    }

    @Test
    public void showListsTasksGroupedByProject() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "show");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                        + lines(
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        "",
                        "training",
                        "    [ ] 3: Four Elements of Simple Design",
                        "")
                        + PROMPT));
    }

    @Test
    public void showPrintsEmptyProjects() {
        assertThat(session("add project secrets", "show"),
                is(PROMPT + PROMPT + lines("secrets", "") + PROMPT));
    }

    @Test
    public void checkAndUncheckToggleTheTask() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check 1",
                "show",
                "uncheck 1",
                "show");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT + PROMPT
                        + PROMPT + lines(
                        "secrets",
                        "    [x] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        "")
                        + PROMPT + PROMPT + lines(
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        "")
                        + PROMPT));
    }

    @Test
    public void addTaskToUnknownProjectReportsError() {
        assertThat(session("add task nowhere Something"),
                is(PROMPT + lines("Could not find a project with the name \"nowhere\".") + PROMPT));
    }

    @Test
    public void checkUnknownTaskReportsError() {
        assertThat(session("check 42"),
                is(PROMPT + lines("Could not find a task with an ID of 42.") + PROMPT));
    }

    @Test
    public void uncheckUnknownTaskReportsError() {
        assertThat(session("uncheck 42"),
                is(PROMPT + lines("Could not find a task with an ID of 42.") + PROMPT));
    }

    @Test
    public void unknownCommandReportsError() {
        assertThat(session("dance"),
                is(PROMPT + lines("I don't know what the command \"dance\" is.") + PROMPT));
    }

    @Test
    public void helpListsTheCommands() {
        assertThat(session("help"), is(PROMPT + lines(
                "Commands:",
                "  show",
                "  add project <project name>",
                "  add task <project name> [--id <task ID>] <task description>",
                "  check <task ID>",
                "  uncheck <task ID>",
                "  delete <task ID>",
                "  today",
                "  deadline <task ID> <date: yyyy-MM-dd>",
                "") + PROMPT));
    }

    @Test
    public void deadlineIsShownNextToTheTask() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "deadline 1 2026-12-25",
                "show");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                        + lines(
                        "secrets",
                        "    [ ] 1: Eat more donuts. (deadline: 2026-12-25)",
                        "    [ ] 2: Destroy all humans.",
                        "")
                        + PROMPT));
    }

    @Test
    public void deadlineCanBeChanged() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "deadline 1 2026-12-25",
                "deadline 1 2027-01-05",
                "show");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT + PROMPT + PROMPT
                        + lines("secrets", "    [ ] 1: Eat more donuts. (deadline: 2027-01-05)", "")
                        + PROMPT));
    }

    @Test
    public void deadlineOfUnknownTaskReportsError() {
        assertThat(session("deadline 9 2026-12-25"),
                is(PROMPT + lines("Could not find a task with an ID of 9.") + PROMPT));
    }

    @Test
    public void deadlineWithInvalidDateReportsError() {
        String output = session("add project secrets", "add task secrets Eat more donuts.",
                "deadline 1 tomorrow", "deadline 1 2026-02-30");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT
                        + lines("Invalid date \"tomorrow\": use the format yyyy-MM-dd.")
                        + PROMPT
                        + lines("Invalid date \"2026-02-30\": use the format yyyy-MM-dd.")
                        + PROMPT));
    }

    @Test
    public void deadlineWithoutArgumentsIsAnError() {
        assertThat(session("deadline 1"),
                is(PROMPT + lines("I don't know what the command \"deadline\" is.") + PROMPT));
    }

    @Test
    public void tasksCanHaveCustomAlphanumericIds() {
        String output = session(
                "add project secrets",
                "add task secrets --id donuts Eat more donuts.",
                "add task secrets Destroy all humans.",
                "check donuts",
                "deadline donuts 2026-12-24",
                "show");
        assertThat(output, is(
                prompts(6)
                        + lines(
                        "secrets",
                        "    [x] donuts: Eat more donuts. (deadline: 2026-12-24)",
                        "    [ ] 1: Destroy all humans.",
                        "")
                        + PROMPT));
    }

    @Test
    public void automaticIdsSkipIdsAlreadyChosenByTheUser() {
        String output = session(
                "add project secrets",
                "add task secrets --id 1 Custom one",
                "add task secrets Automatic",
                "show");
        assertThat(output, is(
                prompts(4)
                        + lines("secrets", "    [ ] 1: Custom one", "    [ ] 2: Automatic", "")
                        + PROMPT));
    }

    @Test
    public void customIdsMustBeUnique() {
        String output = session(
                "add project secrets",
                "add task secrets --id donuts First",
                "add task secrets --id donuts Second");
        assertThat(output, is(
                PROMPT + PROMPT + PROMPT + lines("The task ID \"donuts\" is already in use.") + PROMPT));
    }

    @Test
    public void customIdsRejectSpacesAndSpecialCharacters() {
        String output = session(
                "add project secrets",
                "add task secrets --id do-nuts Eat",
                "add task secrets --id do_nuts Eat",
                "check no way");
        assertThat(output, is(
                PROMPT
                        + PROMPT + lines("Invalid task ID \"do-nuts\": use only letters and digits.")
                        + PROMPT + lines("Invalid task ID \"do_nuts\": use only letters and digits.")
                        + PROMPT + lines("Invalid task ID \"no way\": use only letters and digits.")
                        + PROMPT));
    }

    @Test
    public void deleteRemovesTheTaskPermanently() {
        String output = session(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "delete 1",
                "show",
                "check 1");
        assertThat(output, is(
                prompts(4)
                        + PROMPT + lines("secrets", "    [ ] 2: Destroy all humans.", "")
                        + PROMPT + lines("Could not find a task with an ID of 1.")
                        + PROMPT));
    }

    @Test
    public void deleteUnknownTaskReportsError() {
        assertThat(session("delete 7"),
                is(PROMPT + lines("Could not find a task with an ID of 7.") + PROMPT));
    }

    @Test
    public void deletedCustomIdCanBeReused() {
        String output = session(
                "add project secrets",
                "add task secrets --id donuts First",
                "delete donuts",
                "add task secrets --id donuts Second",
                "show");
        assertThat(output, is(
                prompts(5) + lines("secrets", "    [ ] donuts: Second", "") + PROMPT));
    }

    private static final String TODAY = "2026-12-04";

    @Test
    public void todayListsPendingTasksDueToday() {
        String output = session(
                "add project secrets",
                "add project training",
                "add project empty",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add task secrets Buy milk",
                "add task training Refactor",
                "deadline 1 2026-12-04",
                "deadline 2 2026-12-05",
                "deadline 3 2026-12-04",
                "deadline 4 2026-12-04",
                "check 3",
                "today");
        assertThat(output, is(
                prompts(13)
                        + lines(
                        "secrets",
                        "    [ ] 1: Eat more donuts. (deadline: 2026-12-04)",
                        "",
                        "training",
                        "    [ ] 4: Refactor (deadline: 2026-12-04)",
                        "")
                        + PROMPT));
    }

    @Test
    public void todayPrintsNothingWhenNothingIsDue() {
        assertThat(session("today"), is(PROMPT + PROMPT));
    }

    private static String prompts(int count) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            result.append(PROMPT);
        }
        return result.toString();
    }

    private static String session(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());

        StringWriter output = new StringWriter();
        PrintWriter out = new PrintWriter(output);
        new TaskList(new BufferedReader(new StringReader(input.toString())), out, () -> new Day(TODAY)).run();
        out.flush();
        return output.toString();
    }

    private static String lines(String... lines) {
        StringBuilder result = new StringBuilder();
        for (String line : lines) {
            result.append(line).append(lineSeparator());
        }
        return result.toString();
    }
}
