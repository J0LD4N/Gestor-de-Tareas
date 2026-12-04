package com.codurance.training.tasks.domain;

public interface GroupSink {
    void group(GroupTitle title, Tasks tasks);
}
