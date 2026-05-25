package com.hexatest.main;

import com.hexatest.adapters.input.http.HttpApp;
import com.hexatest.adapters.input.http.controllers.tasks.AssignTaskToUserController;
import com.hexatest.adapters.input.http.controllers.tasks.CreateTaskController;
import com.hexatest.adapters.input.http.controllers.tasks.GetTasksController;
import com.hexatest.adapters.input.http.controllers.users.CreateUserController;
import com.hexatest.adapters.input.http.controllers.users.GetUsersController;
import com.hexatest.adapters.output.repositories.InMemoryTaskRepository;
import com.hexatest.adapters.output.repositories.InMemoryUserRepository;
import com.hexatest.core.application.usecases.tasks.AssignTaskToUserUseCase;
import com.hexatest.core.application.usecases.tasks.CreateTaskUseCase;
import com.hexatest.core.application.usecases.tasks.GetTasksUseCase;
import com.hexatest.core.application.usecases.users.CreateUserUseCase;
import com.hexatest.core.application.usecases.users.GetUsersUseCase;

// ============================================================
// COMPOSITION ROOT — equivalente exacto de src/main/http.ts
// ============================================================
// Es el ÚNICO lugar donde se instancian clases concretas.
// Todo lo demás trabaja con interfaces (ports).
//
// Orden de construcción (igual que en TS):
//   1. Repositories (output adapters)  — infraestructura
//   2. Use cases (application core)    — lógica de negocio
//   3. Controllers (input adapters)    — HTTP
//   4. HttpApp                         — servidor
//
// Sin DI framework: el compilador verifica el cableado en tiempo de compilación.
// ============================================================
public class Main {

    public static void main(String[] args) throws Exception {

        // 1. Output adapters (repositorios en memoria)
        var userRepository = new InMemoryUserRepository();
        var taskRepository = new InMemoryTaskRepository();

        // 2. Use cases — reciben interfaces, nunca implementaciones concretas
        var getUsersUseCase         = new GetUsersUseCase(userRepository);
        var createUserUseCase       = new CreateUserUseCase(userRepository);
        var getTasksUseCase         = new GetTasksUseCase(taskRepository);
        var createTaskUseCase       = new CreateTaskUseCase(taskRepository);
        var assignTaskToUserUseCase = new AssignTaskToUserUseCase(taskRepository);

        // 3. Input adapters (controladores HTTP) — reciben interfaces de use case
        var getUsersController        = new GetUsersController(getUsersUseCase);
        var createUserController      = new CreateUserController(createUserUseCase);
        var getTasksController        = new GetTasksController(getTasksUseCase);
        var createTaskController      = new CreateTaskController(createTaskUseCase);
        var assignTaskController      = new AssignTaskToUserController(assignTaskToUserUseCase);

        // 4. Servidor HTTP — equivale a buildApp() + app.listen()
        var app = new HttpApp(
            getTasksController,
            createTaskController,
            assignTaskController,
            getUsersController,
            createUserController
        );

        app.start(3000);
    }
}
