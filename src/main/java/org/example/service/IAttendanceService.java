package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.attendance_request.AddAttendanceRequest;
import org.example.request.attendance_request.EditAttendanceRequest;
import org.example.response.*;
import java.util.List;

public interface IAttendanceService {
    IdResponse addAttendance(AddAttendanceRequest request) throws ServerException;
    void editAttendance(EditAttendanceRequest request) throws ServerException;
    void deleteAttendance(IdRequest request) throws ServerException;
    AttendanceResponse getAttendanceById(IdRequest request) throws ServerException;
    List<AttendanceResponse> getAttendanceByLesson(IdRequest request) throws ServerException;
    List<AttendanceResponse> getAttendanceByStudent(IdRequest request) throws ServerException;
}
