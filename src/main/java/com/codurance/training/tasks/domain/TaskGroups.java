package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;

/** Resultado de una vista: tareas agrupadas bajo un titulo, en orden. */
public final class TaskGroups {
    private final Map<GroupTitle, Tasks> groups = new LinkedHashMap<>();

    void add(GroupTitle title, Tasks tasks) {
        groups.put(title, tasks);
    }

    public void writeTo(GroupSink sink) {
        for (Map.Entry<GroupTitle, Tasks> group : groups.entrySet()) {
            sink.group(group.getKey(), group.getValue());
        }
    }
}
