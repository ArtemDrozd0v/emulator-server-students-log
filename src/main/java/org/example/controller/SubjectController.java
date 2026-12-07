package org.example.controller;

import org.example.exception.ValidationsException;
import org.example.service.ISubjectService;
import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.subject_request.AddSubjectRequest;
import org.example.request.subject_request.EditSubjectRequest;
import org.example.response.*;

import java.util.List;

public class SubjectController {
    private final ISubjectService service;

    public SubjectController(ISubjectService service) {
        this.service = service;
    }

    public ResponseEntity<CommonResponse<IdResponse>> addSubject(AddSubjectRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.CREATED, new CommonResponse<>(service.addSubject(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<Void>> editSubject(EditSubjectRequest request) {
        try {
            service.editSubject(request);
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(null));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<Void>> deleteSubject(IdRequest request) {
        try {
            service.deleteSubject(request);
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(null));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<List<SubjectResponse>>> getSubjects() {
        try {
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(service.getSubjects()));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }

    public ResponseEntity<CommonResponse<SubjectResponse>> getSubjectById(IdRequest request) {
        try {
            return new ResponseEntity<>(HttpStatus.OK, new CommonResponse<>(service.getSubjectById(request)));
        } catch (ValidationsException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST, new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (ServerException e) {
            return new ResponseEntity<>(e.getHttpStatus(), new CommonResponse<>(e.getCode(), e.getMessage(), e.getDetails()));
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.SERVER_ERROR, new CommonResponse<>(500, "Internal server error", null));
        }
    }
}
