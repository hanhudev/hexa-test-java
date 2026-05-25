package com.hexatest.adapters.input.http.controllers.tasks;

import com.hexatest.adapters.input.http.JsonSerializer;
import com.hexatest.core.application.ports.input.ICreateTaskUseCase;
import com.hexatest.core.domain.tasks.Task;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class CreateTaskController {

    private final ICreateTaskUseCase createTaskUseCase;

    public CreateTaskController(ICreateTaskUseCase createTaskUseCase) {
        this.createTaskUseCase = createTaskUseCase;
    }

    public void handle(HttpExchange exchange) throws IOException {
        // TS: const { title } = req.body
        String body = readBody(exchange);
        String title = JsonSerializer.extractString(body, "title");

        if (title == null) {
            sendJson(exchange, 400, "{\"error\":\"title is required\"}");
            return;
        }

        Task task = createTaskUseCase.execute(title);
        sendJson(exchange, 201, JsonSerializer.toJson(task));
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
