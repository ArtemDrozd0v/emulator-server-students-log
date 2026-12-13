package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.lesson_request.AddLessonRequest;
import org.example.request.lesson_request.EditLessonRequest;
import org.example.request.lesson_request.GetLessonsByGroupRequest;
import org.example.request.lesson_request.GetLessonsByTeacherRequest;
import org.example.response.*;
import java.util.List;

public interface ILessonService {
    IdResponse addLesson(AddLessonRequest request) throws ServerException;
    void editLesson(EditLessonRequest request) throws ServerException;
    void deleteLesson(IdRequest request) throws ServerException;
    List<LessonResponse> getLessonsByGroup(GetLessonsByGroupRequest request) throws ServerException;
    List<LessonResponse> getLessonsByTeacher(GetLessonsByTeacherRequest request) throws ServerException;
    LessonWithAttendanceResponse getLessonById(IdRequest request) throws ServerException;
}
