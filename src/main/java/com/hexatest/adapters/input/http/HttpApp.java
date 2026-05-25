package com.hexatest.adapters.input.http;

import com.hexatest.adapters.input.http.controllers.tasks.AssignTaskToUserController;
import com.hexatest.adapters.input.http.controllers.tasks.CreateTaskController;
import com.hexatest.adapters.input.http.controllers.tasks.GetTasksController;
import com.hexatest.adapters.input.http.controllers.users.CreateUserController;
import com.hexatest.adapters.input.http.controllers.users.GetUsersController;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Equivalente a app.ts + routes/tasks.routes.ts + routes/users.routes.ts combinados.
//
// En TS, Express Router hace el dispatch por método y path automáticamente.
// Aquí lo hacemos explícito con HttpServer.createContext() + condicionales.
//
// HttpServer (com.sun.net.httpserver) viene incluido en el JDK — sin Maven dependencies.
public class HttpApp {

    private final GetTasksController      getTasksController;
    private final CreateTaskController    createTaskController;
    private final AssignTaskToUserController assignTaskToUserController;
    private final GetUsersController      getUsersController;
    private final CreateUserController    createUserController;

    public HttpApp(
        GetTasksController      getTasksController,
        CreateTaskController    createTaskController,
        AssignTaskToUserController assignTaskToUserController,
        GetUsersController      getUsersController,
        CreateUserController    createUserController
    ) {
        this.getTasksController          = getTasksController;
        this.createTaskController        = createTaskController;
        this.assignTaskToUserController  = assignTaskToUserController;
        this.getUsersController          = getUsersController;
        this.createUserController        = createUserController;
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Equivalente a: app.use("/tasks", tasksRouter)
        server.createContext("/tasks", this::handleTasks);

        // Equivalente a: app.use("/users", usersRouter)
        server.createContext("/users", this::handleUsers);

        server.start();
        System.out.println("HTTP server running on port " + port);
    }

    // --- Equivalente a routes/tasks.routes.ts ---
    // En Express: router.get("/", ...) y router.post("/", ...)
    // Aquí: dispatch manual por método y path.

    private void handleTasks(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path   = exchange.getRequestURI().getPath();

        // GET /tasks
        if ("GET".equals(method) && "/tasks".equals(path)) {
            getTasksController.handle(exchange);
            return;
        }

        // POST /tasks
        if ("POST".equals(method) && "/tasks".equals(path)) {
            createTaskController.handle(exchange);
            return;
        }

        // PATCH /tasks/{id}/assign  →  req.params.id en Express
        Pattern assignPattern = Pattern.compile("^/tasks/([^/]+)/assign$");
        Matcher m = assignPattern.matcher(path);
        if ("PATCH".equals(method) && m.matches()) {
            String taskId = m.group(1);
            assignTaskToUserController.handle(exchange, taskId);
            return;
        }

        exchange.sendResponseHeaders(404, -1);
        exchange.close();
    }

    // --- Equivalente a routes/users.routes.ts ---

    private void handleUsers(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path   = exchange.getRequestURI().getPath();

        if ("GET".equals(method) && "/users".equals(path)) {
            getUsersController.handle(exchange);
            return;
        }

        if ("POST".equals(method) && "/users".equals(path)) {
            createUserController.handle(exchange);
            return;
        }

        exchange.sendResponseHeaders(404, -1);
        exchange.close();
    }
}
