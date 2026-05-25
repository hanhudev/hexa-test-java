package com.hexatest.core.application.ports.input;

import com.hexatest.core.domain.tasks.Task;
import java.util.List;

// TS: Promise<Task[]>  →  List<Task> (síncrono; en memoria no necesitamos async)
public interface IGetTasksUseCase {
    List<Task> execute();
}
