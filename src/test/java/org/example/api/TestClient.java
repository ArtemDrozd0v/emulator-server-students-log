package org.example.api;

import org.example.Server;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestClient {
    private final Server server = new Server();
    private final ObjectMapper mapper = new ObjectMapper();

    JsonNode send(String command, int expectedStatus) {
        String response = server.accept(command);
        JsonNode json = mapper.readTree(response);
        assertEquals(expectedStatus, json.get("httpStatusCode").asInt(), response);

        JsonNode body = json.get("body");
        assertEquals(expectedStatus < 400, body.get("success").asBoolean(), response);
        return body;
    }
}
