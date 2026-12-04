package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class TaskId {
    private final String value;

    /** Solo letras y digitos: sin espacios ni caracteres especiales. */
    public TaskId(String value) {
        if (!value.matches("[A-Za-z0-9]+")) {
            throw new InvalidTaskId(value);
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TaskId && value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
