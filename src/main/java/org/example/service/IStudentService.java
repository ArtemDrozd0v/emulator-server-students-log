package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.student_request.AddStudentRequest;
import org.example.request.student_request.EditStudentRequest;
import org.example.response.*;
import java.util.List;

public interface IStudentService {
    IdResponse addStudent(AddStudentRequest request) throws ServerException;
    void editStudent(EditStudentRequest request) throws ServerException;
    void deleteStudent(IdRequest request) throws ServerException;
    List<StudentResponse> getStudents() throws ServerException;
    StudentResponse getStudentById(IdRequest request) throws ServerException;
    List<StudentResponse> getStudentsByGroup(IdRequest request) throws ServerException;
}
