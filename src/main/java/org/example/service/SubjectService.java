package org.example.service;

import org.example.converter.subject_converter.SubjectEntityConverter;
import org.example.converter.subject_converter.SubjectRequestConverter;
import org.example.entity.SubjectEntity;
import org.example.exception.ServerErrors;
import org.example.exception.ServerException;
import org.example.exception.RepositoryException;
import org.example.exception.ValidationsException;
import org.example.repository.subject_repository.ISubjectRepository;
import org.example.request.IdRequest;
import org.example.request.subject_request.AddSubjectRequest;
import org.example.request.subject_request.EditSubjectRequest;
import org.example.response.*;
import org.example.validators.request.IdRequestValidator;
import org.example.validators.request.subject_validator.AddSubjectValidator;
import org.example.validators.request.subject_validator.EditSubjectValidator;

import org.example.repository.lesson_repository.ILessonRepository;

import java.util.List;

public class SubjectService implements ISubjectService {
    private final ILessonRepository lessonRepository;
    private final ISubjectRepository subjectRepository;
    private final AddSubjectValidator addSubjectValidator;
    private final EditSubjectValidator editSubjectValidator;
    private final SubjectEntityConverter subjectEntityConverter;
    private final SubjectRequestConverter subjectRequestConverter;
    private final IdRequestValidator idRequestValidator;

    public SubjectService(ILessonRepository lessonRepository, ISubjectRepository subjectRepository, AddSubjectValidator addSubjectValidator, EditSubjectValidator editSubjectValidator, SubjectEntityConverter subjectEntityConverter, SubjectRequestConverter subjectRequestConverter, IdRequestValidator idRequestValidator) {
        this.lessonRepository = lessonRepository;
        this.idRequestValidator = idRequestValidator;
        this.subjectRepository = subjectRepository;
        this.addSubjectValidator = addSubjectValidator;
        this.editSubjectValidator = editSubjectValidator;
        this.subjectEntityConverter = subjectEntityConverter;
        this.subjectRequestConverter = subjectRequestConverter;
    }

    @Override
    public IdResponse addSubject(AddSubjectRequest request) throws ServerException {
        List<String> errors = addSubjectValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on adding subject", ServerErrors.SUBJECT_VALIDATION_ERROR.getCode(), errors);
        }
        SubjectEntity subjectEntity = subjectRequestConverter.toEntity(request);
        try {
            if (subjectRepository.getAll().stream().anyMatch(subject -> subject.getName().equals(request.getName()))) {
                throw new ServerException("Subject already created", ServerErrors.SUBJECT_NAME_IN_USED.getCode(), null);
            }
            long id = subjectRepository.create(subjectEntity);
            return new IdResponse(id);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to add subject: DB error", e, ServerErrors.SUBJECT_ADD_ERROR.getCode(), null);
        }
    }

    @Override
    public void editSubject(EditSubjectRequest request) throws ServerException {
        List<String> errors = editSubjectValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on editing subject", ServerErrors.SUBJECT_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            SubjectEntity existingSubject = subjectRepository.getById(request.getId());
            if (existingSubject == null) {
                throw new ServerException("Subject not found", ServerErrors.SUBJECT_NOT_FOUND.getCode(), null);
            }
            if (subjectRepository.getAll().stream().anyMatch(subject -> subject.getId() != request.getId() && subject.getName().equals(request.getName()))) {
                throw new ServerException("Subject already created", ServerErrors.SUBJECT_NAME_IN_USED.getCode(), null);
            }
            SubjectEntity subjectEntity = subjectRequestConverter.toEntity(request, existingSubject.getCreatedAt());
            subjectRepository.update(subjectEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to edit subject: DB error", e, ServerErrors.SUBJECT_EDIT_ERROR.getCode(), null);
        }
    }

    @Override
    public void deleteSubject(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on deleting subject", ServerErrors.SUBJECT_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            if (subjectRepository.getById(request.getId()) == null) {
                throw new ServerException("Subject not found", ServerErrors.SUBJECT_NOT_FOUND.getCode(), null);
            }
            if (lessonRepository.existsBySubjectId(request.getId())) {
                throw new ServerException("Subject has dependent records", ServerErrors.SUBJECT_IN_USE.getCode(), null);
            }
            subjectRepository.deleteById(request.getId());
        } catch (RepositoryException e) {
            throw new ServerException("Unable to delete subject: DB error", e, ServerErrors.SUBJECT_DELETE_ERROR.getCode(), null);
        }
    }

    @Override
    public List<SubjectResponse> getSubjects() throws ServerException {
        try {
            return subjectRepository.getAll().stream()
                    .map(subjectEntityConverter::toResponse)
                    .toList();
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get subject: DB error", e, ServerErrors.SUBJECT_GET_ERROR.getCode(), null);
        }
    }

    @Override
    public SubjectResponse getSubjectById(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on getting subject", ServerErrors.SUBJECT_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            SubjectEntity subjectEntity = subjectRepository.getById(request.getId());
            if (subjectEntity == null) {
                throw new ServerException("Subject not found", ServerErrors.SUBJECT_NOT_FOUND.getCode(), null);
            }
            return subjectEntityConverter.toResponse(subjectEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get subject: DB error", e, ServerErrors.SUBJECT_GET_ERROR.getCode(), null);
        }
    }
}
