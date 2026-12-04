package com.codurance.training.tasks.domain;

/** Puerto: el dominio no conoce el reloj del sistema, solo pregunta por "hoy". */
public interface Calendar {
    Day today();
}
