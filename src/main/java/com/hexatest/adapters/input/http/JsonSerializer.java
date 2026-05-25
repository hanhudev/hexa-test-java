package com.hexatest.adapters.input.http;

import com.hexatest.core.domain.tasks.Task;
import com.hexatest.core.domain.users.User;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// Serialización manual: sin librerías externas.
// En TS, Express + res.json() hacía esto automáticamente.
// En Java puro, es responsabilidad del adapter HTTP.
// En un proyecto real usarías Jackson: ObjectMapper.writeValueAsString(obj).
public class JsonSerializer {

    // --- Serialización ---

    public static String toJson(User user) {
        String userId = user.getId()   == null ? "null" : "\"" + user.getId()   + "\"";
        String name   = user.getName() == null ? "null" : "\"" + user.getName() + "\"";
        return "{\"id\":" + userId + ",\"name\":" + name + "}";
    }

    public static String toJson(Task task) {
        String id     = task.getId()     == null ? "null" : "\"" + task.getId()     + "\"";
        String title  = task.getTitle()  == null ? "null" : "\"" + task.getTitle()  + "\"";
        String userId = task.getUserId() == null ? "null" : "\"" + task.getUserId() + "\"";
        return "{\"id\":" + id + ",\"title\":" + title + ",\"userId\":" + userId + "}";
    }

    public static String toJsonArray(List<?> items) {
        return items.stream()
            .map(item -> {
                if (item instanceof User u) return toJson(u);
                if (item instanceof Task t) return toJson(t);
                throw new IllegalArgumentException("Unknown type: " + item.getClass());
            })
            .collect(Collectors.joining(",", "[", "]"));
    }

    // --- Deserialización simple para bodies planos {"key":"value"} ---

    public static String extractString(String json, String key) {
        Pattern p = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }
}
