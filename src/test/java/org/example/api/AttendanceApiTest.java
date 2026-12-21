package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AttendanceApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addAttendance() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("""
                /addTeacher {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович"}
                """, 201);
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-10","lessonNumber":1}
                """, 201);
        client.send("""
                /addStudent {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович",
                             "groupId":1,"status":"ACTIVE"}
                """, 201);
        client.send("""
                /addAttendance {"lessonId":1,"studentId":1,"status":"PRESENT"}
                """, 201);
    }

    @Test
    void getAttendanceByStudent() {
        var records = client.send("/getAttendanceByStudent {\"id\":1}", 200).get("data");
        assertEquals(1, records.size());
    }

    @Test
    void getAttendanceByLesson() {
        var records = client.send("/getAttendanceByLesson {\"id\":1}", 200).get("data");
        assertEquals(1, records.size());
    }

    @Test
    void editAttendance() {
        client.send("""
                /editAttendance {"id":1,"lessonId":1,"studentId":1,"status":"ABSENT"}
                """, 200);

        var record = client.send("/getAttendanceById {\"id\":1}", 200).get("data");
        assertEquals("ABSENT", record.get("status").asString());
    }

    @Test
    void deleteAttendance() {
        client.send("/deleteAttendance {\"id\":1}", 200);
        client.send("/getAttendanceById {\"id\":1}", 404);
    }
}
