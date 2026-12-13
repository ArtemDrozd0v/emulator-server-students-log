package org.example.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubjectApiTest {
    private final TestClient client = new TestClient();

    @Test
    void editSubject() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("/editSubject {\"id\":1,\"name\":\"Математика\"}", 200);

        var subject = client.send("/getSubjectById {\"id\":1}", 200).get("data");
        assertEquals("Математика", subject.get("name").asString());
    }

    @Test
    void duplicateNameDoesNotCreateSecondSubject() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        var error = client.send("/addSubject {\"name\":\"Физика\"}", 422);
        assertEquals(405, error.get("errorCode").asInt());

        var subjects = client.send("/getSubjects {}", 200).get("data");
        assertEquals(1, subjects.size());
    }

    @Test
    void deleteSubject() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("/deleteSubject {\"id\":1}", 200);
        client.send("/getSubjectById {\"id\":1}", 404);
    }

    @Test
    void emptySubjectNameIsInvalid() {
        var error = client.send("/addSubject {\"name\":\"\"}", 400);
        assertEquals(400, error.get("errorCode").asInt());
        assertEquals(0, client.send("/getSubjects {}", 200).get("data").size());
    }

    @Test
    void cannotRenameSubjectToExistingName() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("/addSubject {\"name\":\"Химия\"}", 201);

        var error = client.send("/editSubject {\"id\":2,\"name\":\"Физика\"}", 422);
        assertEquals(405, error.get("errorCode").asInt());
        var subject = client.send("/getSubjectById {\"id\":2}", 200).get("data");
        assertEquals("Химия", subject.get("name").asString());
    }

    @Test
    void subjectCanKeepItsOwnName() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("/editSubject {\"id\":1,\"name\":\"Физика\"}", 200);
        assertEquals(1, client.send("/getSubjects {}", 200).get("data").size());
    }

    @Test
    void cannotDeleteMissingSubject() {
        var error = client.send("/deleteSubject {\"id\":99}", 404);
        assertEquals(406, error.get("errorCode").asInt());
    }
}
