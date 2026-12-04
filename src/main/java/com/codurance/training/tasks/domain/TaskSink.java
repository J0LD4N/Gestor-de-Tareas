package com.codurance.training.tasks.domain;

/**
 * Puerto de salida: el dominio "se escribe" en un TaskSink sin exponer getters.
 * La infraestructura decide como serializar cada objeto de valor.
 */
public interface TaskSink {
    void task(TaskId id, Description description, Status status, Deadline deadline);
}
