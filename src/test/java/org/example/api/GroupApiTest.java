package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addGroup() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
    }

    @Test
    void getGroups() {
        var groups = client.send("/getStudentGroups {}", 200).get("data");
        assertEquals(1, groups.size());
    }

    @Test
    void editGroup() {
        client.send("/editStudentGroup {\"id\":1,\"name\":\"А-2\"}", 200);

        var group = client.send("/getStudentGroupById {\"id\":1}", 200).get("data");
        assertEquals("А-2", group.get("name").asString());
    }

    @Test
    void deleteGroup() {
        client.send("/deleteStudentGroup {\"id\":1}", 200);
        client.send("/getStudentGroupById {\"id\":1}", 404);
    }
}
