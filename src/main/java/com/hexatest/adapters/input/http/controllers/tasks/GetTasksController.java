package com.hexatest.adapters.input.http.controllers.tasks;

import com.hexatest.adapters.input.http.JsonSerializer;
import com.hexatest.core.application.ports.input.IGetTasksUseCase;
import com.hexatest.core.domain.tasks.Task;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

// Equivalente exacto de GetTasksController.ts:
//   - recibe IGetTasksUseCase (interfaz, no clase concreta)
//   - llama execute() y responde con JSON
// La diferencia: HttpExchange en lugar de (req, res) de Express.
public class GetTasksController {

    private final IGetTasksUseCase getTasksUseCase;

    public GetTasksController(IGetTasksUseCase getTasksUseCase) {
        this.getTasksUseCase = getTasksUseCase;
    }

    public void handle(HttpExchange exchange) throws IOException {
        List<Task> tasks = getTasksUseCase.execute();
        sendJson(exchange, 200, JsonSerializer.toJsonArray(tasks));
    }

    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
