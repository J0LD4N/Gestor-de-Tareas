package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.ByDate;
import com.codurance.training.tasks.domain.ByDeadline;
import com.codurance.training.tasks.domain.ByProject;
import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DomainError;
import com.codurance.training.tasks.domain.DueToday;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;
import java.io.PrintWriter;

/** Traduce lineas de texto a operaciones del dominio y presenta el resultado. */
public final class CommandInterpreter {
    private static final String ID_OPTION = "--id";

    private final TaskBoard board;
    private final PrintWriter out;
    private final Calendar calendar;
    private final ConsolePresenter presenter;

    public CommandInterpreter(TaskBoard board, PrintWriter out, Calendar calendar) {
        this.board = board;
        this.calendar = calendar;
        this.out = out;
        this.presenter = new ConsolePresenter(out);
    }

    public void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        String arguments = commandRest.length > 1 ? commandRest[1] : "";
        try {
            switch (command) {
                case "view":
                    view(arguments, command);
                    break;
                case "today":
                    board.view(new DueToday(calendar)).writeTo(presenter);
                    break;
                case "delete":
                    board.delete(new TaskId(arguments));
                    break;
                case "add":
                    add(arguments, command);
                    break;
                case "check":
                    board.check(new TaskId(arguments));
                    break;
                case "uncheck":
                    board.uncheck(new TaskId(arguments));
                    break;
                case "deadline":
                    deadline(arguments, command);
                    break;
                case "help":
                    help();
                    break;
                default:
                    error(command);
                    break;
            }
        } catch (DomainError e) {
            out.println(e.getMessage());
        }
    }

    private void add(String arguments, String command) {
        String[] subcommandRest = arguments.split(" ", 2);
        if (subcommandRest.length == 2 && subcommandRest[0].equals("project")) {
            board.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommandRest.length == 2 && subcommandRest[0].equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            if (projectTask.length < 2) {
                error(command);
                return;
            }
            addTask(new ProjectName(projectTask[0]), projectTask[1]);
        }
    }

    private void addTask(ProjectName project, String idAndDescription) {
        String[] customId = idAndDescription.split(" ", 3);
        if (customId[0].equals(ID_OPTION) && customId.length == 3) {
            board.addTask(project, new TaskId(customId[1]), new Description(customId[2]));
        } else {
            board.addTask(project, new Description(idAndDescription));
        }
    }

    private void deadline(String arguments, String command) {
        String[] idDate = arguments.split(" ");
        if (idDate.length != 2) {
            error(command);
            return;
        }
        board.assignDeadline(new TaskId(idDate[0]), new Deadline(new Day(idDate[1])));
    }

    private void view(String arguments, String command) {
        switch (arguments) {
            case "by project":
                board.view(new ByProject()).writeTo(presenter);
                break;
            case "by date":
                board.view(new ByDate()).writeTo(presenter);
                break;
            case "by deadline":
                board.view(new ByDeadline()).writeTo(presenter);
                break;
            default:
                error(command);
                break;
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [--id <task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  delete <task ID>");
        out.println("  today");
        out.println("  deadline <task ID> <date: yyyy-MM-dd>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
