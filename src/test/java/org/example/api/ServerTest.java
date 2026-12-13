package org.example.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerTest {
    private final TestClient client = new TestClient();

    @Test
    void unknownEndpointReturns404() {
        var body = client.send("/unknown {}", 404);
        assertEquals("Unknown endpoint", body.get("errorMessage").asString());
    }

    @Test
    void missingBodyReturns400() {
        client.send("/getStudentGroups", 400);
    }

    @Test
    void invalidJsonReturns400() {
        client.send("/addStudentGroup {", 400);
    }

    @Test
    void fractionalIdReturns400() {
        client.send("/getStudentById {\"id\":1.5}", 400);
    }

    @Test
    void emptyCommandReturns400() {
        client.send("   ", 400);
    }

    @Test
    void arrayInsteadOfObjectReturns400() {
        client.send("/getStudentGroups []", 400);
    }

    @Test
    void acceptsExtraSpacesAndTabs() {
        client.send("  /addStudentGroup \t  {\"name\":\"ММБ 500\"}  ", 201);
        var groups = client.send("  /getStudentGroups   {}  ", 200).get("data");
        assertEquals("ММБ 500", groups.get(0).get("name").asString());
    }

    @Test
    void invalidRequestDoesNotClearSavedData() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("/editSubject {", 400);

        var subject = client.send("/getSubjectById {\"id\":1}", 200).get("data");
        assertEquals("Физика", subject.get("name").asString());
    }
}
