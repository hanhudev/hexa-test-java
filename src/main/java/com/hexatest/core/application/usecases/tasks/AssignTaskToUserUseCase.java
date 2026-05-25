package com.hexatest.core.application.usecases.tasks;

import com.hexatest.core.application.ports.input.IAssignTaskToUserUseCase;
import com.hexatest.core.application.ports.output.TaskRepository;

public class AssignTaskToUserUseCase implements IAssignTaskToUserUseCase {

    private final TaskRepository taskRepository;

    public AssignTaskToUserUseCase(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public void execute(String taskId, String userId) {
        taskRepository.assign(taskId, userId);
    }
}
