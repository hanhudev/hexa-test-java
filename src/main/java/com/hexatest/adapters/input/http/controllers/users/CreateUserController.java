package com.hexatest.adapters.input.http.controllers.users;

import com.hexatest.adapters.input.http.JsonSerializer;
import com.hexatest.core.application.ports.input.ICreateUserUseCase;
import com.hexatest.core.domain.users.User;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class CreateUserController {

    private final ICreateUserUseCase createUserUseCase;

    public CreateUserController(ICreateUserUseCase createUserUseCase) {
        this.createUserUseCase = createUserUseCase;
    }

    public void handle(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        String name  = JsonSerializer.extractString(body, "name");

        if (name == null) {
            sendJson(exchange, 400, "{\"error\":\"name is required\"}");
            return;
        }

        User user = createUserUseCase.execute(name);
        sendJson(exchange, 201, JsonSerializer.toJson(user));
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
