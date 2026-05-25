package com.hexatest.adapters.input.http.controllers.tasks;

import com.hexatest.adapters.input.http.JsonSerializer;
import com.hexatest.core.application.ports.input.IAssignTaskToUserUseCase;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class AssignTaskToUserController {

    private final IAssignTaskToUserUseCase assignTaskToUserUseCase;

    public AssignTaskToUserController(IAssignTaskToUserUseCase assignTaskToUserUseCase) {
        this.assignTaskToUserUseCase = assignTaskToUserUseCase;
    }

    // taskId se extrae del path por el handler de rutas (equivale a req.params.id en Express)
    public void handle(HttpExchange exchange, String taskId) throws IOException {
        String body   = readBody(exchange);
        String userId = JsonSerializer.extractString(body, "userId");

        if (userId == null) {
            sendJson(exchange, 400, "{\"error\":\"userId is required\"}");
            return;
        }

        try {
            assignTaskToUserUseCase.execute(taskId, userId);
            sendJson(exchange, 200, "{\"ok\":true}");
        } catch (RuntimeException e) {
            sendJson(exchange, 404, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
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
