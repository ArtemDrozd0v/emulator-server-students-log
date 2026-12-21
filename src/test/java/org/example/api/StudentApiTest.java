package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StudentApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addStudent() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("""
                /addStudent {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                             "groupId":1,"status":"ACTIVE"}
                """, 201);
    }

    @Test
    void getStudents() {
        var students = client.send("/getStudents {}", 200).get("data");
        assertEquals(1, students.size());
    }

    @Test
    void getStudentsByGroup() {
        var students = client.send("/getStudentsByGroup {\"id\":1}", 200).get("data");
        assertEquals(1, students.size());
    }

    @Test
    void editStudent() {
        client.send("""
                /editStudent {"id":1,"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                              "groupId":1,"status":"ACADEMIC"}
                """, 200);

        var student = client.send("/getStudentById {\"id\":1}", 200).get("data");
        assertEquals("ACADEMIC", student.get("status").asString());
    }

    @Test
    void deleteStudent() {
        client.send("/deleteStudent {\"id\":1}", 200);
        client.send("/getStudentById {\"id\":1}", 404);
    }
}
