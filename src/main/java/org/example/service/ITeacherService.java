package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.teacher_request.AddTeacherRequest;
import org.example.request.teacher_request.EditTeacherRequest;
import org.example.response.*;
import java.util.List;

public interface ITeacherService {
    IdResponse addTeacher(AddTeacherRequest request) throws ServerException;
    void editTeacher(EditTeacherRequest request) throws ServerException;
    void deleteTeacher(IdRequest request) throws ServerException;
    List<TeacherResponse> getTeachers() throws ServerException;
    TeacherResponse getTeacherById(IdRequest request) throws ServerException;
}
