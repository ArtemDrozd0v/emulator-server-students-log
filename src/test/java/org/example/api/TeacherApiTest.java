package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TeacherApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addTeacher() {
        client.send("""
                /addTeacher {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович"}
                """, 201);
    }

    @Test
    void getTeachers() {
        var teachers = client.send("/getTeachers {}", 200).get("data");
        assertEquals(1, teachers.size());
    }

    @Test
    void editTeacher() {
        client.send("""
                /editTeacher {"id":1,"lastName":"Петров","firstName":"Иван","middleName":"Иванович"}
                """, 200);

        var teacher = client.send("/getTeacherById {\"id\":1}", 200).get("data");
        assertEquals("Петров", teacher.get("lastName").asString());
    }

    @Test
    void deleteTeacher() {
        client.send("/deleteTeacher {\"id\":1}", 200);
        client.send("/getTeacherById {\"id\":1}", 404);
    }
}
