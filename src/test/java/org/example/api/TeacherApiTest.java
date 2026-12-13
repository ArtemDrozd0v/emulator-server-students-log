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
        assertEquals("Иванов", teachers.get(0).get("lastName").asString());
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

    @Test
    void emptyLastNameIsInvalid() {
        var error = client.send("""
                /addTeacher {"lastName":"","firstName":"Иван","middleName":"Иванович"}
                """, 400);

        assertEquals(300, error.get("errorCode").asInt());
        assertEquals(1, client.send("/getTeachers {}", 200).get("data").size());
    }

    @Test
    void invalidEditKeepsTeacherData() {
        var before = client.send("/getTeacherById {\"id\":1}", 200).get("data");
        client.send("""
                /editTeacher {"id":1,"lastName":"Петров","firstName":"","middleName":"Иванович"}
                """, 400);

        var after = client.send("/getTeacherById {\"id\":1}", 200).get("data");
        assertEquals(before, after);
    }

    @Test
    void cannotEditMissingTeacher() {
        var error = client.send("""
                /editTeacher {"id":99,"lastName":"Петров","firstName":"Иван","middleName":"Иванович"}
                """, 404);
        assertEquals(305, error.get("errorCode").asInt());
    }

    @Test
    void deletingOneTeacherKeepsAnother() {
        client.send("""
                /addTeacher {"lastName":"Сидоров","firstName":"Олег","middleName":"Иванович"}
                """, 201);
        client.send("/deleteTeacher {\"id\":1}", 200);

        var teachers = client.send("/getTeachers {}", 200).get("data");
        assertEquals(1, teachers.size());
        assertEquals("Сидоров", teachers.get(0).get("lastName").asString());
    }
}
