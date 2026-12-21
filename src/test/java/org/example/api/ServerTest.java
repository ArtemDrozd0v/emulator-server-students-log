package org.example.api;

import org.junit.jupiter.api.Test;

class ServerTest {
    private final TestClient client = new TestClient();

    @Test
    void unknownEndpointReturns404() {
        client.send("/unknown {}", 404);
    }

    @Test
    void invalidJsonReturns400() {
        client.send("/addStudentGroup {", 400);
    }
}
