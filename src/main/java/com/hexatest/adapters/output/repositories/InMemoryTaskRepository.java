package com.hexatest.adapters.output.repositories;

import com.hexatest.core.application.ports.output.TaskRepository;
import com.hexatest.core.domain.tasks.Task;
import java.util.ArrayList;
import java.util.List;

// Adapter de salida: implementa el output port con almacenamiento en memoria.
// La regla de dependencia se cumple: este adapter (en adapters/) depende de la
// interfaz TaskRepository (en core/), nunca al revés.
public class InMemoryTaskRepository implements TaskRepository {

    private final List<Task> tasks = new ArrayList<>(List.of(
        new Task("1", "Learn Hexagonal")
    ));

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(tasks);
    }

    @Override
    public void create(Task task) {
        tasks.add(task);
    }

    @Override
    public void assign(String taskId, String userId) {
        Task task = tasks.stream()
            .filter(t -> t.getId().equals(taskId))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

        task.setUserId(userId);
    }
}
