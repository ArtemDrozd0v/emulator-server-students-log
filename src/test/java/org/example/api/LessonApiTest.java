package org.example.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LessonApiTest {
    private final TestClient client = new TestClient();

    @BeforeEach
    void addLesson() {
        client.send("/addStudentGroup {\"name\":\"А-1\"}", 201);
        client.send("/addSubject {\"name\":\"Физика\"}", 201);
        client.send("""
                /addTeacher {"lastName":"Иванов","firstName":"Иван","middleName":"Иванович"}
                """, 201);
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-10","lessonNumber":1}
                """, 201);
    }

    @Test
    void getLessonsByGroup() {
        var lessons = client.send("""
                /getLessonsByGroup {"groupId":1,"startDate":"2026-09-01","endDate":"2026-09-30"}
                """, 200).get("data");
        assertEquals(1, lessons.size());
    }

    @Test
    void getLessonsByTeacher() {
        var lessons = client.send("""
                /getLessonsByTeacher {"teacherId":1,"startDate":"2026-09-01","endDate":"2026-09-30"}
                """, 200).get("data");
        assertEquals(1, lessons.size());
    }

    @Test
    void editLesson() {
        client.send("""
                /editLesson {"id":1,"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-10","lessonNumber":2}
                """, 200);

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        assertEquals(2, lesson.get("lessonNumber").asInt());
    }

    @Test
    void deleteLesson() {
        client.send("/deleteLesson {\"id\":1}", 200);
        client.send("/getLessonById {\"id\":1}", 404);
    }
}
