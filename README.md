# Task List — refactorización contra *Primitive Obsession*

Aplicación de consola para gestionar listas de tareas por proyecto. Partía de un diseño dominado por
`long`, `String`, `Map` y `List`; ahora tiene un modelo de dominio explícito y la infraestructura
(consola, reloj) está aislada detrás de puertos.

## Comandos

```
view by project                          (sustituye al antiguo "show")
view by date                             tareas agrupadas por fecha de creación (de más antigua a más reciente)
view by deadline                         tareas agrupadas por fecha límite; las que no tienen, al final
add project <project name>
add task <project name> [--id <task ID>] <task description>
check <task ID>
uncheck <task ID>
deadline <task ID> <yyyy-MM-dd>
today                                    tareas pendientes con fecha límite hoy, agrupadas por proyecto
delete <task ID>
help
quit
```

Decisiones de sintaxis (la especificación no las fijaba):

* Las fechas usan formato ISO `yyyy-MM-dd`.
* El ID personalizado se da con `--id` al crear la tarea, para no romper `add task <proyecto> <descripción>`.
  Los IDs solo admiten letras y dígitos. Si no se da ID, se genera uno numérico secuencial que **salta** los ya usados.
* Una tarea con fecha límite se muestra como `[ ] 1: Descripción (deadline: 2026-12-25)`; sin fecha, el formato original no cambia.

## Cómo ejecutar

```
mvn test                    # pruebas
./run                       # compila y arranca la aplicación
```

## Arquitectura

```
com.codurance.training.tasks
├── TaskList                  punto de entrada y bucle de lectura (infraestructura)
├── infrastructure/
│   ├── CommandInterpreter    texto -> operaciones del dominio; captura DomainError y lo imprime
│   ├── ConsolePresenter      dominio -> texto en consola (aquí sí hay String, char, printf)
│   └── SystemCalendar        implementa el puerto Calendar con el reloj del sistema
└── domain/                   sin dependencias de E/S
    ├── Objetos de valor      TaskId, Description, ProjectName, Day, Deadline, GroupTitle, Status
    ├── Entidad               Task
    ├── Agregado              TaskBoard (proyectos + tareas, único punto de entrada de comandos)
    ├── Colecciones 1ª clase  Tasks, TaskGroups
    ├── Vistas (OCP)          TaskView <- ByProject, ByDate, ByDeadline, DueToday
    ├── Puertos               Calendar, TaskSink, GroupSink
    └── Errores de negocio    DomainError <- ProjectNotFound, TaskNotFound, InvalidTaskId,
                              InvalidDate, TaskIdAlreadyInUse
```

### Cómo se ha aislado la infraestructura

* El dominio no importa nada de `java.io` ni lee el reloj: pregunta "hoy" al puerto `Calendar`
  (en los tests se sustituye por una lambda con fecha fija).
* **Salida sin getters.** El dominio no expone `getId()`, `getDescription()`, etc. En su lugar, una
  `Task` o un `TaskGroups` se *escribe* en un puerto (`TaskSink`, `GroupSink`) que implementa la
  infraestructura (`ConsolePresenter`). El dominio entrega objetos de valor; es la infraestructura la que
  decide cómo serializarlos (`toString()`). Así no hace falta ningún DTO y no se mezclan objeto y registro.
* **Entrada.** `CommandInterpreter` es el único sitio que convierte `String` en objetos de valor
  (`new TaskId(texto)`, `new Day(texto)`), y es donde se parsean los comandos.
* Los errores de negocio son `DomainError`; sus mensajes son los que ve el usuario y el intérprete los imprime.

### Frontera de los primitivos

* Los primitivos y `String` solo aparecen en constructores de objetos de valor, variables locales y campos privados.
* La API pública del dominio no recibe ni devuelve primitivos ni colecciones estándar. Las colecciones
  están encapsuladas en `Tasks` y `TaskGroups`.
* Excepciones razonadas: los métodos del contrato de `Object`/JDK (`equals`, `hashCode`, `toString`,
  `compareTo`), y algunos métodos **de visibilidad de paquete** que devuelven `boolean` (`isPending`,
  `isDueOn`, `belongsTo`...) y que solo usan las vistas y el propio agregado, nunca el exterior.

### Objetos de valor y entidades

| Concepto | Tipo | Comportamiento que atrae |
|---|---|---|
| `TaskId` | valor | valida "solo letras y dígitos", igualdad por valor |
| `Day` | valor | parseo ISO y validación (rechaza `2026-02-30`), orden cronológico |
| `Deadline` | valor | fecha límite opcional (`Deadline.none()`), `isDueOn(día)`, orden con "sin fecha" al final |
| `Description`, `ProjectName`, `GroupTitle` | valor | igualdad / identidad por valor |
| `Task` | entidad | `check`, `uncheck`, `assignDeadline`; guarda su estado oculto |
| `TaskBoard` | agregado | alta de proyectos y tareas, IDs únicos, `delete`, `view(TaskView)` |

### Principios aplicados

* **CQS.** Los comandos (`addTask`, `check`, `assignDeadline`, `delete`...) devuelven `void`; las
  consultas (`view`, `writeTo`) no modifican nada.
* **Abierto/Cerrado.** Añadir una forma de visualizar o filtrar tareas es crear una implementación de
  `TaskView` (`ByDate`, `ByDeadline` y `DueToday` se añadieron sin tocar `TaskBoard`).
* **Responsabilidad única.** Parseo, presentación, reglas de negocio y reloj viven en clases distintas.
* **Inversión de dependencias / segregación de interfaces.** El dominio define sus propios puertos
  (`Calendar`, `TaskSink`, `GroupSink`), pequeños y de un solo método (o dos); la infraestructura depende del dominio, no al revés.

## Pruebas

* `ApplicationTest`: pruebas de sistema por entrada/salida de consola; las primeras se escribieron
  **antes** de refactorizar para blindar el comportamiento original.
* `domain/*Test`: pruebas unitarias rápidas y aisladas de objetos de valor, `TaskBoard` y vistas
  (sin consola; `TextSink` es un ayudante de test que implementa los puertos de salida).

## Historial de commits (ciclo pruebas -> refactor -> funcionalidad)

1. `chore` baseline original · `test` pruebas de sistema que fijan el comportamiento actual · `refactor` modelo de dominio y capa de infraestructura aislada.
2. Para cada funcionalidad: (opcional) `refactor` que prepara el terreno -> `test` de aceptacion en rojo -> `feat` que lo pone en verde, con sus pruebas unitarias:
   `deadline` · `today` (refactor: puerto `Calendar`) · IDs personalizables (refactor: generacion de IDs) · `delete` · vistas `view by ...` (refactor: fecha de creacion en `Task`).
3. `docs` este README.

Los commits `test` quedan en rojo a proposito: son las pruebas de aceptacion escritas antes de la implementacion.

## Limitaciones conocidas

* `add project` repetido no vacía el proyecto (el original lo reinicializaba).
* Los IDs de comandos mal formados (`check` sin argumento) devuelven un mensaje de ID inválido; antes la aplicación fallaba con una excepción.
* El estado vive en memoria: al cerrar la aplicación se pierde, igual que en el original.
