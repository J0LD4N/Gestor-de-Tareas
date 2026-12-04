package com.codurance.training.tasks.domain;

public final class GroupTitle {
    private final String value;

    public GroupTitle(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}
