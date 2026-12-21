package org.example.api;

import org.example.converter.student_converter.StudentEntityConverter;
import org.example.converter.student_converter.StudentRequestConverter;
import org.example.entity.GroupEntity;
import org.example.entity.StudentEntity;
import org.example.exception.RepositoryException;
import org.example.exception.ServerErrors;
import org.example.exception.ServerException;
import org.example.model.StudentStatus;
import org.example.repository.attendace_repository.IAttendanceRepository;
import org.example.repository.group_repository.IGroupRepository;
import org.example.repository.student_repository.IStudentRepository;
import org.example.request.IdRequest;
import org.example.request.student_request.AddStudentRequest;
import org.example.request.student_request.EditStudentRequest;
import org.example.service.StudentService;
import org.example.validators.primitive.IdValidator;
import org.example.validators.primitive.NameValidator;
import org.example.validators.primitive.StatusValidator;
import org.example.validators.request.IdRequestValidator;
import org.example.validators.request.student_validator.AddStudentValidator;
import org.example.validators.request.student_validator.EditStudentValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class StudentServiceTestMock {
    private final IStudentRepository studentRepository = mock(IStudentRepository.class);
    private final IGroupRepository groupRepository = mock(IGroupRepository.class);
    private final IAttendanceRepository attendanceRepository = mock(IAttendanceRepository.class);
    private final GroupEntity group = new GroupEntity(1L, "А-1", 0, 0);
    private final StudentEntity student = new StudentEntity(
            5L, "Иванов", "Иван", "Иванович", 1L, StudentStatus.ACTIVE, 0, 0);
    private final RepositoryException repositoryError = new RepositoryException("DB error");
    private StudentService service;

    @BeforeEach
    void setUp() {
        var nameValidator = new NameValidator();
        var idValidator = new IdValidator();
        var statusValidator = new StatusValidator();

        service = new StudentService(
                attendanceRepository, studentRepository, groupRepository,
                new AddStudentValidator(nameValidator, idValidator, statusValidator),
                new EditStudentValidator(nameValidator, idValidator, statusValidator),
                new StudentEntityConverter(), new StudentRequestConverter(),
                new IdRequestValidator(idValidator));
    }

    @Test
    void addStudent() throws ServerException {
        var request = new AddStudentRequest("Иванов", "Иван", "Иванович", 1L, "ACTIVE");
        when(groupRepository.getById(1L)).thenReturn(group);
        when(studentRepository.create(any(StudentEntity.class))).thenReturn(5L);

        var response = service.addStudent(request);

        assertEquals(5L, response.getId());
    }

    @Test
    void addStudentWhenRepositoryFails() {
        var request = new AddStudentRequest("Иванов", "Иван", "Иванович", 1L, "ACTIVE");
        when(groupRepository.getById(1L)).thenReturn(group);
        when(studentRepository.create(any(StudentEntity.class))).thenThrow(repositoryError);

        var error = assertThrows(ServerException.class, () -> service.addStudent(request));

        assertEquals(ServerErrors.STUDENT_ADD_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }

    @Test
    void editStudent() {
        var request = new EditStudentRequest(5L, "Петров", "Иван", "Иванович", 1L, "ACTIVE");
        when(studentRepository.getById(5L)).thenReturn(student);
        when(groupRepository.getById(1L)).thenReturn(group);

        assertDoesNotThrow(() -> service.editStudent(request));
    }

    @Test
    void editStudentWhenRepositoryFails() {
        var request = new EditStudentRequest(5L, "Петров", "Иван", "Иванович", 1L, "ACTIVE");
        when(studentRepository.getById(5L)).thenReturn(student);
        when(groupRepository.getById(1L)).thenReturn(group);
        doThrow(repositoryError).when(studentRepository).update(any(StudentEntity.class));

        var error = assertThrows(ServerException.class, () -> service.editStudent(request));

        assertEquals(ServerErrors.STUDENT_EDIT_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }

    @Test
    void deleteStudent() {
        when(studentRepository.getById(5L)).thenReturn(student);
        when(attendanceRepository.getByStudentId(5L)).thenReturn(List.of());

        assertDoesNotThrow(() -> service.deleteStudent(new IdRequest(5L)));
    }

    @Test
    void deleteStudentWhenRepositoryFails() {
        when(studentRepository.getById(5L)).thenReturn(student);
        when(attendanceRepository.getByStudentId(5L)).thenReturn(List.of());
        doThrow(repositoryError).when(studentRepository).deleteById(5L);

        var error = assertThrows(ServerException.class, () -> service.deleteStudent(new IdRequest(5L)));

        assertEquals(ServerErrors.STUDENT_DELETE_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }

    @Test
    void getStudents() throws ServerException {
        when(studentRepository.getAll()).thenReturn(List.of(student));
        when(groupRepository.getById(1L)).thenReturn(group);

        var students = service.getStudents();

        assertEquals(1, students.size());
        assertEquals("Иванов", students.get(0).getLastName());
    }

    @Test
    void getStudentsWhenRepositoryFails() {
        when(studentRepository.getAll()).thenThrow(repositoryError);

        var error = assertThrows(ServerException.class, service::getStudents);

        assertEquals(ServerErrors.STUDENT_GET_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }

    @Test
    void getStudentById() throws ServerException {
        when(studentRepository.getById(5L)).thenReturn(student);
        when(groupRepository.getById(1L)).thenReturn(group);

        var result = service.getStudentById(new IdRequest(5L));

        assertEquals(5L, result.getId());
        assertEquals("А-1", result.getGroup().getName());
    }

    @Test
    void getStudentByIdWhenRepositoryFails() {
        when(studentRepository.getById(5L)).thenThrow(repositoryError);

        var error = assertThrows(ServerException.class, () -> service.getStudentById(new IdRequest(5L)));

        assertEquals(ServerErrors.STUDENT_GET_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }

    @Test
    void getStudentsByGroup() throws ServerException {
        when(groupRepository.getById(1L)).thenReturn(group);
        when(studentRepository.getByGroupId(1L)).thenReturn(List.of(student));

        var students = service.getStudentsByGroup(new IdRequest(1L));

        assertEquals(1, students.size());
        assertEquals(5L, students.get(0).getId());
        assertEquals(1L, students.get(0).getGroup().getId());
    }

    @Test
    void getStudentsByGroupWhenRepositoryFails() {
        when(groupRepository.getById(1L)).thenReturn(group);
        when(studentRepository.getByGroupId(1L)).thenThrow(repositoryError);

        var error = assertThrows(ServerException.class, () -> service.getStudentsByGroup(new IdRequest(1L)));

        assertEquals(ServerErrors.STUDENT_GET_ERROR.getCode(), error.getCode());
        assertSame(repositoryError, error.getCause());
    }
}
