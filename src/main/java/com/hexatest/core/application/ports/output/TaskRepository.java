package com.hexatest.core.application.ports.output;

import com.hexatest.core.domain.tasks.Task;
import java.util.List;

// Output port: define lo que la app NECESITA de la infraestructura.
// Los use cases dependen de esta interfaz, nunca de la implementación concreta.
public interface TaskRepository {
    List<Task> findAll();
    void create(Task task);
    void assign(String taskId, String userId);
}
