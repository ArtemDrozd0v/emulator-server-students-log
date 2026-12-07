package org.example.service;

import org.example.converter.attendance_converter.AttendanceEntityConverter;
import org.example.converter.attendance_converter.AttendanceRequestConverter;
import org.example.entity.*;
import org.example.exception.ServerErrors;
import org.example.exception.ServerException;
import org.example.exception.RepositoryException;
import org.example.exception.ValidationsException;
import org.example.repository.attendace_repository.IAttendanceRepository;
import org.example.repository.group_repository.IGroupRepository;
import org.example.repository.lesson_repository.ILessonRepository;
import org.example.repository.student_repository.IStudentRepository;
import org.example.repository.subject_repository.ISubjectRepository;
import org.example.repository.teacher_repository.ITeacherRepository;
import org.example.request.IdRequest;
import org.example.request.attendance_request.AddAttendanceRequest;
import org.example.request.attendance_request.EditAttendanceRequest;
import org.example.response.*;
import org.example.validators.request.IdRequestValidator;
import org.example.validators.request.attendance_validator.AddAttendanceValidator;
import org.example.validators.request.attendance_validator.EditAttendanceValidator;

import java.util.List;

public class AttendanceService implements IAttendanceService {
    private final IAttendanceRepository attendanceRepository;
    private final ILessonRepository lessonRepository;
    private final IStudentRepository studentRepository;
    private final IGroupRepository groupRepository;
    private final ISubjectRepository subjectRepository;
    private final ITeacherRepository teacherRepository;
    private final AddAttendanceValidator addAttendanceValidator;
    private final EditAttendanceValidator editAttendanceValidator;
    private final AttendanceEntityConverter attendanceEntityConverter;
    private final AttendanceRequestConverter attendanceRequestConverter;
    private final IdRequestValidator idRequestValidator;

    public AttendanceService(IAttendanceRepository attendanceRepository, ILessonRepository lessonRepository, IStudentRepository studentRepository, IGroupRepository groupRepository, ISubjectRepository subjectRepository, ITeacherRepository teacherRepository, AddAttendanceValidator addAttendanceValidator, EditAttendanceValidator editAttendanceValidator, AttendanceEntityConverter attendanceEntityConverter, AttendanceRequestConverter attendanceRequestConverter, IdRequestValidator idRequestValidator) {
        this.idRequestValidator = idRequestValidator;
        this.attendanceRepository = attendanceRepository;
        this.lessonRepository = lessonRepository;
        this.studentRepository = studentRepository;
        this.groupRepository = groupRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.addAttendanceValidator = addAttendanceValidator;
        this.editAttendanceValidator = editAttendanceValidator;
        this.attendanceEntityConverter = attendanceEntityConverter;
        this.attendanceRequestConverter = attendanceRequestConverter;
    }

    @Override
    public IdResponse addAttendance(AddAttendanceRequest request) throws ServerException {
        List<String> errors = addAttendanceValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on adding attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        AttendanceEntity attendanceEntity = attendanceRequestConverter.toEntity(request);
        try {
            if (lessonRepository.getById(request.getLessonId()) == null) {
                throw new ServerException("Lesson not found", ServerErrors.LESSON_NOT_FOUND.getCode(), null);
            }
            if (studentRepository.getById(request.getStudentId()) == null) {
                throw new ServerException("Student not found", ServerErrors.STUDENT_NOT_FOUND.getCode(), null);
            }
            long id = attendanceRepository.create(attendanceEntity);
            return new IdResponse(id);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to add attendance: DB error", e, ServerErrors.ATTENDANCE_ADD_ERROR.getCode(), null);
        }
    }

    @Override
    public void editAttendance(EditAttendanceRequest request) throws ServerException {
        List<String> errors = editAttendanceValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on editing attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            AttendanceEntity existingAttendance = attendanceRepository.getById(request.getId());
            if (existingAttendance == null) {
                throw new ServerException("Attendance not found", ServerErrors.ATTENDANCE_NOT_FOUND.getCode(), null);
            }
            if (lessonRepository.getById(request.getLessonId()) == null) {
                throw new ServerException("Lesson not found", ServerErrors.LESSON_NOT_FOUND.getCode(), null);
            }
            if (studentRepository.getById(request.getStudentId()) == null) {
                throw new ServerException("Student not found", ServerErrors.STUDENT_NOT_FOUND.getCode(), null);
            }
            AttendanceEntity attendanceEntity = attendanceRequestConverter.toEntity(request, existingAttendance.getCreatedAt());
            attendanceRepository.update(attendanceEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to edit attendance: DB error", e, ServerErrors.ATTENDANCE_EDIT_ERROR.getCode(), null);
        }
    }

    @Override
    public void deleteAttendance(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on deleting attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            if (attendanceRepository.getById(request.getId()) == null) {
                throw new ServerException("Attendance not found", ServerErrors.ATTENDANCE_NOT_FOUND.getCode(), null);
            }
            attendanceRepository.deleteById(request.getId());
        } catch (RepositoryException e) {
            throw new ServerException("Unable to delete attendance: DB error", e, ServerErrors.ATTENDANCE_DELETE_ERROR.getCode(), null);
        }
    }

    @Override
    public AttendanceResponse getAttendanceById(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on getting attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            AttendanceEntity attendanceEntity = attendanceRepository.getById(request.getId());
            if (attendanceEntity == null) {
                throw new ServerException("Attendance not found", ServerErrors.ATTENDANCE_NOT_FOUND.getCode(), null);
            }
            return toResponse(attendanceEntity);
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get attendance: DB error", e, ServerErrors.ATTENDANCE_GET_ERROR.getCode(), null);
        }
    }

    @Override
    public List<AttendanceResponse> getAttendanceByLesson(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on getting attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            if (lessonRepository.getById(request.getId()) == null) {
                throw new ServerException("Lesson not found", ServerErrors.LESSON_NOT_FOUND.getCode(), null);
            }
            return attendanceRepository.getByLessonId(request.getId()).stream()
                    .map(this::toResponse)
                    .toList();
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get attendance: DB error", e, ServerErrors.ATTENDANCE_GET_ERROR.getCode(), null);
        }
    }

    @Override
    public List<AttendanceResponse> getAttendanceByStudent(IdRequest request) throws ServerException {
        List<String> errors = idRequestValidator.validate(request);
        if (!errors.isEmpty()) {
            throw new ValidationsException("Failed validation on getting attendance", ServerErrors.ATTENDANCE_VALIDATION_ERROR.getCode(), errors);
        }
        try {
            if (studentRepository.getById(request.getId()) == null) {
                throw new ServerException("Student not found", ServerErrors.STUDENT_NOT_FOUND.getCode(), null);
            }
            return attendanceRepository.getByStudentId(request.getId()).stream()
                    .map(this::toResponse)
                    .toList();
        } catch (RepositoryException e) {
            throw new ServerException("Unable to get attendance: DB error", e, ServerErrors.ATTENDANCE_GET_ERROR.getCode(), null);
        }
    }

    private AttendanceResponse toResponse(AttendanceEntity attendance) {
        LessonEntity lesson = lessonRepository.getById(attendance.getLessonId());
        StudentEntity student = studentRepository.getById(attendance.getStudentId());
        GroupEntity studentGroup = groupRepository.getById(student.getGroupId());
        List<GroupEntity> lessonGroups = lesson.getGroupsId().stream()
                .map(groupRepository::getById)
                .toList();
        SubjectEntity subject = subjectRepository.getById(lesson.getSubjectId());
        TeacherEntity teacher = teacherRepository.getById(lesson.getTeacherId());
        return attendanceEntityConverter.toResponse(attendance, lesson, student, studentGroup, lessonGroups, subject, teacher);
    }
}
