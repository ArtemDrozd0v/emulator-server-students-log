package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SubjectApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addSubject() {
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
    }

    @Test
    void getSubjects() {
        var subjects = client.send("/getSubjects {}", 200).get("data");
        assertEquals(1, subjects.size());
    }

    @Test
    void editSubject() {
        client.send("/editSubject {\"id\":1,\"name\":\"Математика\"}", 200);

        var subject = client.send("/getSubjectById {\"id\":1}", 200).get("data");
        assertEquals("Математика", subject.get("name").asString());
    }

    @Test
    void deleteSubject() {
        client.send("/deleteSubject {\"id\":1}", 200);
        client.send("/getSubjectById {\"id\":1}", 404);
    }
}
