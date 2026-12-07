package org.example.service;

import org.example.converter.group_converter.GroupEntityConverter;
import org.example.converter.group_converter.GroupRequestConverter;
import org.example.entity.GroupEntity;
import org.example.exception.ServerErrors;
import org.example.exception.ServerException;
import org.example.exception.RepositoryException;
import org.example.exception.ValidationsException;
import org.example.repository.group_repository.IGroupRepository;
import org.example.request.IdRequest;
import org.example.request.group_request.AddGroupRequest;
import org.example.request.group_request.EditGroupRequest;
import org.example.response.GroupResponse;
import org.example.response.IdResponse;
import org.example.validators.request.IdRequestValidator;
import org.example.validators.request.group_validator.AddGroupValidator;
import org.example.validators.request.group_validator.EditGroupValidator;

import org.example.repository.student_repository.IStudentRepository;

import org.example.repository.lesson_repository.ILessonRepository;

import java.util.List;

public class GroupService implements IGroupService {
    private final ILessonRepository lessonRepository;
    private final IStudentRepository studentRepository;
    private final IGroupRepository groupRepository;
    private final AddGroupValidator addGroupValidator;
    private final EditGroupValidator editGroupValidator;
    private final GroupEntityConverter groupEntityConverter;
    private final GroupRequestConverter groupRequestConverter;
    private final IdRequestValidator idRequestValidator;

    public GroupService(ILessonRepository lessonRepository, IStudentRepository studentRepository, IGroupRepository groupRepository, AddGroupValidator addGroupValidator, EditGroupValidator editGroupValidator, GroupEntityConverter groupEntityConverter, GroupRequestConverter groupRequestConverter, IdRequestValidator idRequestValidator) {
        this.studentRepository = studentRepository;
        this.lessonRepository = lessonRepository;
        this.idRequestValidator = idRequestValidator;
        this.groupRepository = groupRepository;
        this.addGroupValidator = addGroupValidator;
        this.editGroupValidator = editGroupValidator;
        this.groupEntityConverter = groupEntityConverter;
        this.groupRequestConverter = groupRequestConverter;
    }

    @Override
    public IdResponse addStudentGroup(AddGroupRequest request) throws ServerException {
        List<String> errors = addGroupValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on adding group", ServerErrors.GROUP_VALIDATION_ERROR.getCode(), errors);
        }
        GroupEntity groupEntity = groupRequestConverter.toEntity(request);
        try {
            if (groupRepository.findByName(request.getName())) {
                throw new ServerException("Group already created", ServerErrors.GROUP_NAME_IN_USED.getCode(), errors);
            }
            long id = groupRepository.create(groupEntity);
            return new IdResponse(id);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to add group" + request + ": DB error", e, ServerErrors.GROUP_ADD_ERROR.getCode(), null);
        }
    }

    @Override
    public void editStudentGroup(EditGroupRequest request) throws ServerException {
        List<String> errors = editGroupValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on editing group", ServerErrors.GROUP_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            GroupEntity existingGroup = groupRepository.getById(request.getId());
            if (existingGroup == null) {
                 throw new ServerException("Group not found", ServerErrors.GROUP_NOT_FOUND.getCode(), null);
            }
            if (!existingGroup.getName().equals(request.getName()) && groupRepository.findByName(request.getName())) {
                 throw new ServerException("Group already created", ServerErrors.GROUP_NAME_IN_USED.getCode(), errors);
            }
            GroupEntity groupEntity = groupRequestConverter.toEntity(request, existingGroup.getCreatedAt());
            groupRepository.update(groupEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to edit group" + request + ": DB error", e, ServerErrors.GROUP_EDIT_ERROR.getCode(), null);
        }
    }

    @Override
    public void deleteStudentGroup(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on deleting group", ServerErrors.GROUP_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            if (groupRepository.getById(request.getId()) == null) {
                 throw new ServerException("Group not found", ServerErrors.GROUP_NOT_FOUND.getCode(), null);
            }
            if (!studentRepository.getByGroupId(request.getId()).isEmpty() || lessonRepository.existsByGroupId(request.getId())) {
                 throw new ServerException("Group has dependent records", ServerErrors.GROUP_IN_USE.getCode(), null);
            }
            groupRepository.deleteById(request.getId());
        } catch (RepositoryException e) {
            throw new ServerException("Unable to delete group" + request + ": DB error", e, ServerErrors.GROUP_DELETE_ERROR.getCode(), null);
        }
    }

    @Override
    public List<GroupResponse> getStudentGroups() throws ServerException {
        try {
            return groupRepository.getAll().stream()
                    .map(groupEntityConverter::toResponse)
                    .toList();
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get groups: DB error", e, ServerErrors.GROUP_GET_ERROR.getCode(), null);
        }
    }

    @Override
    public GroupResponse getStudentGroupById(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on getting group", ServerErrors.GROUP_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            GroupEntity groupEntity = groupRepository.getById(request.getId());
            if (groupEntity == null) {
                 throw new ServerException("Group not found", ServerErrors.GROUP_NOT_FOUND.getCode(), null);
            }
            return groupEntityConverter.toResponse(groupEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get group" + request + ": DB error", e, ServerErrors.GROUP_GET_ERROR.getCode(), null);
        }
    }
}
