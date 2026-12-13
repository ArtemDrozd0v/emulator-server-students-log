package org.example.service;

import org.example.exception.ServerException;
import org.example.request.IdRequest;
import org.example.request.group_request.AddGroupRequest;
import org.example.request.group_request.EditGroupRequest;
import org.example.response.GroupResponse;
import org.example.response.IdResponse;
import java.util.List;

public interface IGroupService {
    IdResponse addStudentGroup(AddGroupRequest request) throws ServerException;
    void editStudentGroup(EditGroupRequest request) throws ServerException;
    void deleteStudentGroup(IdRequest request) throws ServerException;
    List<GroupResponse> getStudentGroups() throws ServerException;
    GroupResponse getStudentGroupById(IdRequest request) throws ServerException;
}
