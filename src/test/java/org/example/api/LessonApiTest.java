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
    void editLesson() {
        client.send("""
                /editLesson {"id":1,"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-11","lessonNumber":2}
                """, 200);

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        assertEquals("2026-09-11", lesson.get("date").asString());
        assertEquals(2, lesson.get("lessonNumber").asInt());
    }

    @Test
    void groupScheduleIncludesOnlyRequestedDates() {
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-11","lessonNumber":1}
                """, 201);

        var result = client.send("""
                /getLessonsByGroup {"groupId":1,"startDate":"2026-09-10","endDate":"2026-09-10"}
                """, 200);

        var lessons = result.get("data");
        assertEquals(1, lessons.size());
        assertEquals("2026-09-10", lessons.get(0).get("date").asString());
    }

    @Test
    void getTeacherSchedule() {
        var result = client.send("""
                /getLessonsByTeacher {"teacherId":1,"startDate":"2026-09-01","endDate":"2026-09-30"}
                """, 200);

        var lessons = result.get("data");
        assertEquals(1, lessons.size());
        assertEquals("Физика", lessons.get(0).get("subject").get("name").asString());
    }

    @Test
    void cannotDeleteRecordsUsedByLesson() {
        client.send("/deleteTeacher {\"id\":1}", 422);
        client.send("/deleteSubject {\"id\":1}", 422);
        client.send("/deleteStudentGroup {\"id\":1}", 422);
    }

    @Test
    void deleteLesson() {
        client.send("/deleteLesson {\"id\":1}", 200);
        client.send("/getLessonById {\"id\":1}", 404);
    }

    @Test
    void lessonNeedsAtLeastOneGroup() {
        var error = client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[],"date":"2026-09-10","lessonNumber":2}
                """, 400);
        assertEquals(500, error.get("errorCode").asInt());
    }

    @Test
    void lessonNeedsExistingSubject() {
        var error = client.send("""
                /addLesson {"subjectId":99,"teacherId":1,"groupIds":[1],"date":"2026-09-10","lessonNumber":2}
                """, 404);
        assertEquals(406, error.get("errorCode").asInt());
    }

    @Test
    void lessonNeedsExistingTeacher() {
        var error = client.send("""
                /addLesson {"subjectId":1,"teacherId":99,"groupIds":[1],"date":"2026-09-10","lessonNumber":2}
                """, 404);
        assertEquals(305, error.get("errorCode").asInt());
    }

    @Test
    void allLessonGroupsMustExist() {
        var error = client.send("""
                /editLesson {"id":1,"subjectId":1,"teacherId":1,"groupIds":[1,99],"date":"2026-09-10","lessonNumber":2}
                """, 404);
        assertEquals(106, error.get("errorCode").asInt());

        var lesson = client.send("/getLessonById {\"id\":1}", 200).get("data");
        assertEquals(1, lesson.get("groups").size());
        assertEquals(1, lesson.get("lessonNumber").asInt());
    }

    @Test
    void startDateCannotBeAfterEndDate() {
        var error = client.send("""
                /getLessonsByGroup {"groupId":1,"startDate":"2026-09-11","endDate":"2026-09-10"}
                """, 400);
        assertEquals(500, error.get("errorCode").asInt());
    }

    @Test
    void scheduleIsSortedByDateAndLessonNumber() {
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-09","lessonNumber":3}
                """, 201);
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1],"date":"2026-09-09","lessonNumber":2}
                """, 201);

        var lessons = client.send("""
                /getLessonsByTeacher {"teacherId":1,"startDate":"2026-09-09","endDate":"2026-09-10"}
                """, 200).get("data");

        assertEquals(3, lessons.size());
        assertEquals(3, lessons.get(0).get("id").asInt());
        assertEquals(2, lessons.get(1).get("id").asInt());
        assertEquals(1, lessons.get(2).get("id").asInt());
    }

    @Test
    void secondGroupSeesOnlyItsSharedLesson() {
        client.send("/addStudentGroup {\"name\":\"А-2\"}", 201);
        client.send("""
                /addLesson {"subjectId":1,"teacherId":1,"groupIds":[1,2],"date":"2026-09-10","lessonNumber":2}
                """, 201);

        var lessons = client.send("""
                /getLessonsByGroup {"groupId":2,"startDate":"2026-09-01","endDate":"2026-09-30"}
                """, 200).get("data");
        assertEquals(1, lessons.size());
        assertEquals(2, lessons.get(0).get("id").asInt());
        assertEquals(2, lessons.get(0).get("groups").size());
    }
}
