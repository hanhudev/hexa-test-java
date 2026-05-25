package com.hexatest.adapters.input.http.controllers.users;

import com.hexatest.adapters.input.http.JsonSerializer;
import com.hexatest.core.application.ports.input.IGetUsersUseCase;
import com.hexatest.core.domain.users.User;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class GetUsersController {

    private final IGetUsersUseCase getUsersUseCase;

    public GetUsersController(IGetUsersUseCase getUsersUseCase) {
        this.getUsersUseCase = getUsersUseCase;
    }

    public void handle(HttpExchange exchange) throws IOException {
        List<User> users = getUsersUseCase.execute();
        sendJson(exchange, 200, JsonSerializer.toJsonArray(users));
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
