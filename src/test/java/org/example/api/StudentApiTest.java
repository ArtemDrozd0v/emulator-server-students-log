package org.example.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentApiTest {
    private final TestClient client = new TestClient();
    private static final String ADD_STUDENT = """
            /addStudent {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                         "groupId":1,"status":"ACTIVE"}
            """;

    @Test
    void studentNeedsExistingGroup() {
        var error = client.send(ADD_STUDENT, 404);
        assertEquals(106, error.get("errorCode").asInt());
        assertEquals(0, client.send("/getStudents {}", 200).get("data").size());
    }

    @Test
    void moveStudentToAnotherGroup() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/addStudentGroup {\"name\":\"А-2\"}", 201);
        client.send(ADD_STUDENT, 201);
        client.send("""
                /editStudent {"id":1,"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                              "groupId":2,"status":"ACTIVE"}
                """, 200);

        var student = client.send("/getStudentById {\"id\":1}", 200).get("data");
        assertEquals("А-2", student.get("group").get("name").asString());
        var oldGroup = client.send("/getStudentsByGroup {\"id\":1}", 200);
        assertEquals(0, oldGroup.get("data").size());
        var newGroup = client.send("/getStudentsByGroup {\"id\":2}", 200);
        assertEquals(1, newGroup.get("data").size());
    }

    @Test
    void groupCanBeDeletedOnlyAfterStudentIsRemoved() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send(ADD_STUDENT, 201);

        var error = client.send("/deleteStudentGroup {\"id\":1}", 422);
        assertEquals(107, error.get("errorCode").asInt());

        client.send("/deleteStudent {\"id\":1}", 200);
        client.send("/deleteStudentGroup {\"id\":1}", 200);
    }

    @Test
    void unknownStudentStatusIsInvalid() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        var error = client.send("""
                /addStudent {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                             "groupId":1,"status":"UNKNOWN"}
                """, 400);

        assertEquals(200, error.get("errorCode").asInt());
        assertEquals(0, client.send("/getStudents {}", 200).get("data").size());
    }

    @Test
    void changeStudentStatusToAcademic() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send(ADD_STUDENT, 201);
        client.send("""
                /editStudent {"id":1,"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                              "groupId":1,"status":"ACADEMIC"}
                """, 200);

        var student = client.send("/getStudentById {\"id\":1}", 200).get("data");
        assertEquals("ACADEMIC", student.get("status").asString());
    }

    @Test
    void cannotMoveStudentToMissingGroup() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send(ADD_STUDENT, 201);
        var error = client.send("""
                /editStudent {"id":1,"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                              "groupId":99,"status":"ACTIVE"}
                """, 404);

        assertEquals(106, error.get("errorCode").asInt());
        var student = client.send("/getStudentById {\"id\":1}", 200).get("data");
        assertEquals(1, student.get("group").get("id").asInt());
    }

    @Test
    void studentShowsUpdatedGroupName() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send(ADD_STUDENT, 201);
        client.send("/editStudentGroup {\"id\":1,\"name\":\"Б-1\"}", 200);

        var students = client.send("/getStudents {}", 200).get("data");
        assertEquals("Б-1", students.get(0).get("group").get("name").asString());
    }

    @Test
    void cannotListStudentsOfMissingGroup() {
        var error = client.send("/getStudentsByGroup {\"id\":99}", 404);
        assertEquals(106, error.get("errorCode").asInt());
    }

    @Test
    void cannotDeleteStudentTwice() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send(ADD_STUDENT, 201);
        client.send("/deleteStudent {\"id\":1}", 200);

        var error = client.send("/deleteStudent {\"id\":1}", 404);
        assertEquals(205, error.get("errorCode").asInt());
    }
}
