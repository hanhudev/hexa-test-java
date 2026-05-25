package com.hexatest.core.application.usecases.tasks;

import com.hexatest.core.application.ports.input.IGetTasksUseCase;
import com.hexatest.core.application.ports.output.TaskRepository;
import com.hexatest.core.domain.tasks.Task;
import java.util.List;

// Implementa el input port, recibe el output port por constructor.
// Idéntico al patrón TS: implements + private readonly en constructor.
public class GetTasksUseCase implements IGetTasksUseCase {

    private final TaskRepository taskRepository;

    public GetTasksUseCase(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> execute() {
        return taskRepository.findAll();
    }
}
