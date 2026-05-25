package com.hexatest.core.application.ports.input;

import com.hexatest.core.domain.tasks.Task;

public interface ICreateTaskUseCase {
    Task execute(String title);
}
