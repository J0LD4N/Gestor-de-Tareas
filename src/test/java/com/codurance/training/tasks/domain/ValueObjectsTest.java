package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ValueObjectsTest {
    @Test
    public void valueObjectsAreComparedByValue() {
        assertThat(new TaskId("1").equals(new TaskId("1")), is(true));
        assertThat(new TaskId("1").hashCode(), is(new TaskId("1").hashCode()));
        assertThat(new TaskId("1").equals(new TaskId("2")), is(false));
        assertThat(new ProjectName("a").equals(new ProjectName("a")), is(true));
    }
}
