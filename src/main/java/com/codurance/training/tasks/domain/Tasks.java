package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;

/** Coleccion de primera clase: oculta la lista estandar. */
public final class Tasks {
    private final List<Task> items = new ArrayList<>();

    void add(Task task) {
        items.add(task);
    }

    Tasks filter(Predicate<Task> criteria) {
        Tasks result = new Tasks();
        for (Task task : items) {
            if (criteria.test(task)) {
                result.add(task);
            }
        }
        return result;
    }

    /** Agrupa por una clave ordenable; los grupos salen ordenados por clave, y las tareas en orden de creacion. */
    <K extends Comparable<K>> TaskGroups groupedBy(Function<Task, K> key, Function<K, GroupTitle> title) {
        Map<K, Tasks> byKey = new TreeMap<>();
        for (Task task : items) {
            byKey.computeIfAbsent(key.apply(task), k -> new Tasks()).add(task);
        }
        TaskGroups groups = new TaskGroups();
        byKey.forEach((k, tasks) -> groups.add(title.apply(k), tasks));
        return groups;
    }

    void remove(Task task) {
        items.remove(task);
    }

    boolean contains(TaskId id) {
        for (Task task : items) {
            if (task.hasId(id)) {
                return true;
            }
        }
        return false;
    }

    boolean isNotEmpty() {
        return !items.isEmpty();
    }

    Task find(TaskId id) {
        for (Task task : items) {
            if (task.hasId(id)) {
                return task;
            }
        }
        throw new TaskNotFound(id);
    }

    public void writeTo(TaskSink sink) {
        for (Task task : items) {
            task.writeTo(sink);
        }
    }
}
