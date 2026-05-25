package com.hexatest.core.application.usecases.tasks;

import com.hexatest.core.application.ports.input.ICreateTaskUseCase;
import com.hexatest.core.application.ports.output.TaskRepository;
import com.hexatest.core.domain.tasks.Task;
import java.util.UUID;

public class CreateTaskUseCase implements ICreateTaskUseCase {

    private final TaskRepository taskRepository;

    public CreateTaskUseCase(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task execute(String title) {
        // TS: crypto.randomUUID()  →  UUID.randomUUID().toString()
        Task task = new Task(UUID.randomUUID().toString(), title);
        taskRepository.create(task);
        return task;
    }
}
