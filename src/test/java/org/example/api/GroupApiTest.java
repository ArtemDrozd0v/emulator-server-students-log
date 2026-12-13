package org.example.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GroupApiTest {
    private final TestClient client = new TestClient();

    @Test
    void addAndGetGroup() {
        var added = client.send("/addStudentGroup {\"name\":\"ММБ 500\"}", 201);
        assertEquals(1, added.get("data").get("id").asInt());

        var group = client.send("/getStudentGroupById {\"id\":1}", 200);
        assertEquals("ММБ 500", group.get("data").get("name").asString());
    }

    @Test
    void editGroup() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        var edited = client.send("/editStudentGroup {\"id\":1,\"name\":\"А-2\"}", 200);
        assertTrue(edited.get("data").isNull());

        var groups = client.send("/getStudentGroups {}", 200).get("data");
        assertEquals(1, groups.size());
        assertEquals("А-2", groups.get(0).get("name").asString());
    }

    @Test
    void deletedGroupIsNotFound() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/deleteStudentGroup {\"id\":1}", 200);

        var body = client.send("/getStudentGroupById {\"id\":1}", 404);
        assertEquals(106, body.get("errorCode").asInt());
    }

    @Test
    void emptyNameReturnsValidationDetails() {
        var body = client.send("/addStudentGroup {\"name\":\"\"}", 400);
        assertEquals(100, body.get("errorCode").asInt());
        assertFalse(body.get("details").isEmpty());
    }

    @Test
    void newServerHasNoGroups() {
        var groups = client.send("/getStudentGroups {}", 200).get("data");
        assertTrue(groups.isArray());
        assertTrue(groups.isEmpty());
    }

    @Test
    void duplicateNameDoesNotCreateSecondGroup() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        var error = client.send("/addStudentGroup {\"name\":\"А-1\"}", 422);

        assertEquals(105, error.get("errorCode").asInt());
        assertEquals(1, client.send("/getStudentGroups {}", 200).get("data").size());
    }

    @Test
    void cannotRenameGroupToExistingName() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/addStudentGroup {\"name\":\"А-2\"}", 201);
        var error = client.send("/editStudentGroup {\"id\":2,\"name\":\"А-1\"}", 422);
        assertEquals(105, error.get("errorCode").asInt());

        var group = client.send("/getStudentGroupById {\"id\":2}", 200).get("data");
        assertEquals("А-2", group.get("name").asString());
    }

    @Test
    void nameCanHaveUpTo100Characters() {
        String name = "А".repeat(100);
        client.send("/addStudentGroup {\"name\":\"" + name + "\"}", 201);
        var error = client.send("/addStudentGroup {\"name\":\"" + name + "Б\"}", 400);

        assertEquals(100, error.get("errorCode").asInt());
        var groups = client.send("/getStudentGroups {}", 200).get("data");
        assertEquals(1, groups.size());
        assertEquals(name, groups.get(0).get("name").asString());
    }

    @Test
    void zeroIdIsInvalid() {
        var error = client.send("/getStudentGroupById {\"id\":0}", 400);
        assertEquals(100, error.get("errorCode").asInt());
    }

    @Test
    void cannotEditMissingGroup() {
        var error = client.send("/editStudentGroup {\"id\":99,\"name\":\"А-1\"}", 404);
        assertEquals(106, error.get("errorCode").asInt());
    }

    @Test
    void deletedGroupIdIsNotReused() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/deleteStudentGroup {\"id\":1}", 200);

        var added = client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        assertEquals(2, added.get("data").get("id").asInt());
        client.send("/getStudentGroupById {\"id\":1}", 404);
    }
}
