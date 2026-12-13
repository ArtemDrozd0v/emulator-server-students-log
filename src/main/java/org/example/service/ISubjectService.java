package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.subject_request.AddSubjectRequest;
import org.example.request.subject_request.EditSubjectRequest;
import org.example.response.*;
import java.util.List;

public interface ISubjectService {
    IdResponse addSubject(AddSubjectRequest request) throws ServerException;
    void editSubject(EditSubjectRequest request) throws ServerException;
    void deleteSubject(IdRequest request) throws ServerException;
    List<SubjectResponse> getSubjects() throws ServerException;
    SubjectResponse getSubjectById(IdRequest request) throws ServerException;
}
