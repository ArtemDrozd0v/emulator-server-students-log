package org.example.controller;

import org.example.exception.ValidationsException;
import org.example.service.ILessonService;
import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.lesson_request.AddLessonRequest;
import org.example.request.lesson_request.EditLessonRequest;
import org.example.request.lesson_request.GetLessonsByGroupRequest;
import org.example.request.lesson_request.GetLessonsByTeacherRequest;
import org.example.response.*;

import java.util.List;

public class LessonController {
    private final ILessonService service;

    public LessonController(ILessonService service) {
        this.service = service;
    }

    public ResponseEntity<CommonResponse<IdResponse>> addLesson(AddLessonRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.CREATED, new CommonResponse<>(service.addLesson(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<Void>> editLesson(EditLessonRequest request) {
        try {
            service.editLesson(request);
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(null));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<Void>> deleteLesson(IdRequest request) {
        try {
            service.deleteLesson(request);
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(null));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<List<LessonResponse>>> getLessonsByGroup(GetLessonsByGroupRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(service.getLessonsByGroup(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<List<LessonResponse>>> getLessonsByTeacher(GetLessonsByTeacherRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(service.getLessonsByTeacher(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<LessonWithAttendanceResponse>> getLessonById(IdRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(service.getLessonById(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }
}
