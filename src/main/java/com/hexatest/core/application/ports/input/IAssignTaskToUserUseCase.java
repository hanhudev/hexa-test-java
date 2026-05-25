package com.hexatest.core.application.ports.input;

public interface IAssignTaskToUserUseCase {
    void execute(String taskId, String userId);
}
