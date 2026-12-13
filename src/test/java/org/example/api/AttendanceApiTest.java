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
                /addStudent {"lastName":"Петров","firstName":"Петр","middleName":"Петрович",
                             "groupId":1,"status":"ACTIVE"}
                """, 201);
        client.send("""
                /addAttendance {"lessonId":1,"studentId":1,"status":"PRESENT"}
                """, 201);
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
    void getAttendanceByStudentAndLesson() {
        var byStudent = client.send("/getAttendanceByStudent {\"id\":1}", 200).get("data");
        var byLesson = client.send("/getAttendanceByLesson {\"id\":1}", 200).get("data");

        assertEquals(1, byStudent.size());
        assertEquals("PRESENT", byStudent.get(0).get("status").asString());
        assertEquals(byStudent, byLesson);
    }

    @Test
    void cannotDeleteStudentOrLessonWithAttendance() {
        client.send("/deleteStudent {\"id\":1}", 422);
        client.send("/deleteLesson {\"id\":1}", 422);
    }

    @Test
    void deleteAttendance() {
        client.send("/deleteAttendance {\"id\":1}", 200);
        client.send("/getAttendanceById {\"id\":1}", 404);

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        assertEquals(0, lesson.get("attendance").size());
    }

    @Test
    void invalidStatusKeepsPreviousAttendance() {
        var error = client.send("""
                /editAttendance {"id":1,"lessonId":1,"studentId":1,"status":"UNKNOWN"}
                """, 400);
        assertEquals(600, error.get("errorCode").asInt());

        var record = client.send("/getAttendanceById {\"id\":1}", 200).get("data");
        assertEquals("PRESENT", record.get("status").asString());
    }

    @Test
    void attendanceNeedsExistingStudent() {
        var error = client.send("""
                /addAttendance {"lessonId":1,"studentId":99,"status":"PRESENT"}
                """, 404);
        assertEquals(205, error.get("errorCode").asInt());
    }

    @Test
    void attendanceNeedsExistingLesson() {
        var error = client.send("""
                /addAttendance {"lessonId":99,"studentId":1,"status":"PRESENT"}
                """, 404);
        assertEquals(505, error.get("errorCode").asInt());
    }

    @Test
    void studentSeesOnlyOwnAttendance() {
        client.send("""
                /addStudent {"lastName":"Сидоров","firstName":"Иван","middleName":"Петрович",
                             "groupId":1,"status":"ACTIVE"}
                """, 201);
        client.send("""
                /addAttendance {"lessonId":1,"studentId":2,"status":"ABSENT"}
                """, 201);

        var records = client.send("/getAttendanceByStudent {\"id\":2}", 200).get("data");
        assertEquals(1, records.size());
        assertEquals("ABSENT", records.get(0).get("status").asString());
        assertEquals("Сидоров", records.get(0).get("student").get("lastName").asString());

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        assertEquals(2, lesson.get("attendance").size());
    }

    @Test
    void lessonShowsEditedAttendance() {
        client.send("""
                /editAttendance {"id":1,"lessonId":1,"studentId":1,"status":"ABSENT"}
                """, 200);

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        var attendance = lesson.get("attendance");
        assertEquals(1, attendance.size());
        assertEquals("ABSENT", attendance.get(0).get("status").asString());
    }

    @Test
    void deletingAttendanceAllowsStudentAndLessonDeletion() {
        client.send("/deleteAttendance {\"id\":1}", 200);
        client.send("/deleteStudent {\"id\":1}", 200);
        client.send("/deleteLesson {\"id\":1}", 200);

        client.send("/getStudentById {\"id\":1}", 404);
        client.send("/getLessonById {\"id\":1}", 404);
    }
}
