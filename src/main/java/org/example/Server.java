package org.example;

import org.example.data_base.DataBase;
import org.example.validators.primitive.AttendanceValidator;
import org.example.validators.primitive.DateValidator;
import org.example.validators.primitive.IdValidator;
import org.example.validators.primitive.NameValidator;
import org.example.validators.primitive.StatusValidator;
import org.example.validators.request.IdRequestValidator;
import org.example.validators.request.attendance_validator.AddAttendanceValidator;
import org.example.validators.request.attendance_validator.EditAttendanceValidator;
import org.example.validators.request.group_validator.AddGroupValidator;
import org.example.validators.request.group_validator.EditGroupValidator;
import org.example.validators.request.lesson_validator.AddLessonValidator;
import org.example.validators.request.lesson_validator.EditLessonValidator;
import org.example.validators.request.lesson_validator.GetLessonsByGroupValidator;
import org.example.validators.request.lesson_validator.GetLessonsByTeacherValidator;
import org.example.validators.request.student_validator.AddStudentValidator;
import org.example.validators.request.student_validator.EditStudentValidator;
import org.example.validators.request.subject_validator.AddSubjectValidator;
import org.example.validators.request.subject_validator.EditSubjectValidator;
import org.example.validators.request.teacher_validator.AddTeacherValidator;
import org.example.validators.request.teacher_validator.EditTeacherValidator;
import org.example.converter.attendance_converter.AttendanceEntityConverter;
import org.example.converter.attendance_converter.AttendanceRequestConverter;
import org.example.converter.group_converter.GroupEntityConverter;
import org.example.converter.group_converter.GroupRequestConverter;
import org.example.converter.lesson_converter.LessonEntityConverter;
import org.example.converter.lesson_converter.LessonRequestConverter;
import org.example.converter.student_converter.StudentEntityConverter;
import org.example.converter.student_converter.StudentRequestConverter;
import org.example.converter.subject_converter.SubjectEntityConverter;
import org.example.converter.subject_converter.SubjectRequestConverter;
import org.example.converter.teacher_converter.TeacherEntityConverter;
import org.example.converter.teacher_converter.TeacherRequestConverter;
import org.example.repository.attendace_repository.AttendanceRepository;
import org.example.repository.group_repository.GroupRepository;
import org.example.repository.lesson_repository.LessonRepository;
import org.example.repository.student_repository.StudentRepository;
import org.example.repository.subject_repository.SubjectRepository;
import org.example.repository.teacher_repository.TeacherRepository;
import org.example.service.AttendanceService;
import org.example.service.GroupService;
import org.example.service.LessonService;
import org.example.service.StudentService;
import org.example.service.SubjectService;
import org.example.service.TeacherService;
import org.example.controller.AttendanceController;
import org.example.controller.GroupController;
import org.example.controller.LessonController;
import org.example.controller.StudentController;
import org.example.controller.SubjectController;
import org.example.controller.TeacherController;
import org.example.request.IdRequest;
import org.example.request.attendance_request.*;
import org.example.request.group_request.*;
import org.example.request.lesson_request.*;
import org.example.request.student_request.*;
import org.example.request.subject_request.*;
import org.example.request.teacher_request.*;
import org.example.response.CommonResponse;
import org.example.response.HttpStatus;
import org.example.response.ResponseEntity;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class Server {
    private final ObjectMapper mapper = new ObjectMapper();
    private final Map<String, Function<String, String>> routes = new HashMap<>();

    private DataBase dataBase;
    private AttendanceValidator attendanceValidator;
    private DateValidator dateValidator;
    private IdValidator idValidator;
    private NameValidator nameValidator;
    private StatusValidator statusValidator;
    private IdRequestValidator idRequestValidator;
    private AddAttendanceValidator addAttendanceValidator;
    private EditAttendanceValidator editAttendanceValidator;
    private AddGroupValidator addGroupValidator;
    private EditGroupValidator editGroupValidator;
    private AddLessonValidator addLessonValidator;
    private EditLessonValidator editLessonValidator;
    private GetLessonsByGroupValidator getLessonsByGroupValidator;
    private GetLessonsByTeacherValidator getLessonsByTeacherValidator;
    private AddStudentValidator addStudentValidator;
    private EditStudentValidator editStudentValidator;
    private AddSubjectValidator addSubjectValidator;
    private EditSubjectValidator editSubjectValidator;
    private AddTeacherValidator addTeacherValidator;
    private EditTeacherValidator editTeacherValidator;
    private AttendanceEntityConverter attendanceEntityConverter;
    private AttendanceRequestConverter attendanceRequestConverter;
    private GroupEntityConverter groupEntityConverter;
    private GroupRequestConverter groupRequestConverter;
    private LessonEntityConverter lessonEntityConverter;
    private LessonRequestConverter lessonRequestConverter;
    private StudentEntityConverter studentEntityConverter;
    private StudentRequestConverter studentRequestConverter;
    private SubjectEntityConverter subjectEntityConverter;
    private SubjectRequestConverter subjectRequestConverter;
    private TeacherEntityConverter teacherEntityConverter;
    private TeacherRequestConverter teacherRequestConverter;
    private AttendanceRepository attendanceRepository;
    private GroupRepository groupRepository;
    private LessonRepository lessonRepository;
    private StudentRepository studentRepository;
    private SubjectRepository subjectRepository;
    private TeacherRepository teacherRepository;
    private AttendanceService attendanceService;
    private GroupService groupService;
    private LessonService lessonService;
    private StudentService studentService;
    private SubjectService subjectService;
    private TeacherService teacherService;
    private AttendanceController attendanceController;
    private GroupController groupController;
    private LessonController lessonController;
    private StudentController studentController;
    private SubjectController subjectController;
    private TeacherController teacherController;

    public void init() {
        dataBase = new DataBase(new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>(), new HashMap<>());
        attendanceValidator = new AttendanceValidator();
        dateValidator = new DateValidator();
        idValidator = new IdValidator();
        nameValidator = new NameValidator();
        statusValidator = new StatusValidator();
        idRequestValidator = new IdRequestValidator(idValidator);
        addAttendanceValidator = new AddAttendanceValidator(idValidator, attendanceValidator);
        editAttendanceValidator = new EditAttendanceValidator(idValidator, attendanceValidator);
        addGroupValidator = new AddGroupValidator(nameValidator);
        editGroupValidator = new EditGroupValidator(nameValidator, idValidator);
        addLessonValidator = new AddLessonValidator(idValidator, dateValidator);
        editLessonValidator = new EditLessonValidator(idValidator, dateValidator);
        getLessonsByGroupValidator = new GetLessonsByGroupValidator(idValidator, dateValidator);
        getLessonsByTeacherValidator = new GetLessonsByTeacherValidator(idValidator, dateValidator);
        addStudentValidator = new AddStudentValidator(nameValidator, idValidator, statusValidator);
        editStudentValidator = new EditStudentValidator(nameValidator, idValidator, statusValidator);
        addSubjectValidator = new AddSubjectValidator(nameValidator);
        editSubjectValidator = new EditSubjectValidator(nameValidator, idValidator);
        addTeacherValidator = new AddTeacherValidator(nameValidator);
        editTeacherValidator = new EditTeacherValidator(nameValidator, idValidator);
        attendanceEntityConverter = new AttendanceEntityConverter();
        attendanceRequestConverter = new AttendanceRequestConverter();
        groupEntityConverter = new GroupEntityConverter();
        groupRequestConverter = new GroupRequestConverter();
        lessonEntityConverter = new LessonEntityConverter();
        lessonRequestConverter = new LessonRequestConverter();
        studentEntityConverter = new StudentEntityConverter();
        studentRequestConverter = new StudentRequestConverter();
        subjectEntityConverter = new SubjectEntityConverter();
        subjectRequestConverter = new SubjectRequestConverter();
        teacherEntityConverter = new TeacherEntityConverter();
        teacherRequestConverter = new TeacherRequestConverter();
        attendanceRepository = new AttendanceRepository(dataBase);
        groupRepository = new GroupRepository(dataBase);
        lessonRepository = new LessonRepository(dataBase);
        studentRepository = new StudentRepository(dataBase);
        subjectRepository = new SubjectRepository(dataBase);
        teacherRepository = new TeacherRepository(dataBase);
        attendanceService = new AttendanceService(attendanceRepository, lessonRepository, studentRepository, groupRepository, subjectRepository, teacherRepository, addAttendanceValidator, editAttendanceValidator, attendanceEntityConverter, attendanceRequestConverter, idRequestValidator);
        groupService = new GroupService(lessonRepository, studentRepository, groupRepository, addGroupValidator, editGroupValidator, groupEntityConverter, groupRequestConverter, idRequestValidator);
        lessonService = new LessonService(lessonRepository, groupRepository, subjectRepository, teacherRepository, attendanceRepository, studentRepository, addLessonValidator, editLessonValidator, lessonEntityConverter, lessonRequestConverter, getLessonsByGroupValidator, getLessonsByTeacherValidator, attendanceEntityConverter, idRequestValidator);
        studentService = new StudentService(attendanceRepository, studentRepository, groupRepository, addStudentValidator, editStudentValidator, studentEntityConverter, studentRequestConverter, idRequestValidator);
        subjectService = new SubjectService(lessonRepository, subjectRepository, addSubjectValidator, editSubjectValidator, subjectEntityConverter, subjectRequestConverter, idRequestValidator);
        teacherService = new TeacherService(lessonRepository, teacherRepository, addTeacherValidator, editTeacherValidator, teacherEntityConverter, teacherRequestConverter, idRequestValidator);
        attendanceController = new AttendanceController(attendanceService);
        groupController = new GroupController(groupService);
        lessonController = new LessonController(lessonService);
        studentController = new StudentController(studentService);
        subjectController = new SubjectController(subjectService);
        teacherController = new TeacherController(teacherService);
        initRoutes();
    }

    private void initRoutes() {
        register("/addStudentGroup", AddGroupRequest.class, groupController::addStudentGroup);
        register("/editStudentGroup", EditGroupRequest.class, groupController::editStudentGroup);
        register("/deleteStudentGroup", IdRequest.class, groupController::deleteStudentGroup);
        register("/getStudentGroups", ObjectNode.class, body -> groupController.getStudentGroups());
        register("/getStudentGroupById", IdRequest.class, groupController::getStudentGroupById);

        register("/addStudent", AddStudentRequest.class, studentController::addStudent);
        register("/editStudent", EditStudentRequest.class, studentController::editStudent);
        register("/deleteStudent", IdRequest.class, studentController::deleteStudent);
        register("/getStudents", ObjectNode.class, body -> studentController.getStudents());
        register("/getStudentById", IdRequest.class, studentController::getStudentById);
        register("/getStudentsByGroup", IdRequest.class, studentController::getStudentsByGroup);

        register("/addTeacher", AddTeacherRequest.class, teacherController::addTeacher);
        register("/editTeacher", EditTeacherRequest.class, teacherController::editTeacher);
        register("/deleteTeacher", IdRequest.class, teacherController::deleteTeacher);
        register("/getTeachers", ObjectNode.class, body -> teacherController.getTeachers());
        register("/getTeacherById", IdRequest.class, teacherController::getTeacherById);

        register("/addSubject", AddSubjectRequest.class, subjectController::addSubject);
        register("/editSubject", EditSubjectRequest.class, subjectController::editSubject);
        register("/deleteSubject", IdRequest.class, subjectController::deleteSubject);
        register("/getSubjects", ObjectNode.class, body -> subjectController.getSubjects());
        register("/getSubjectById", IdRequest.class, subjectController::getSubjectById);

        register("/addLesson", AddLessonRequest.class, lessonController::addLesson);
        register("/editLesson", EditLessonRequest.class, lessonController::editLesson);
        register("/deleteLesson", IdRequest.class, lessonController::deleteLesson);
        register("/getLessonsByGroup", GetLessonsByGroupRequest.class, lessonController::getLessonsByGroup);
        register("/getLessonsByTeacher", GetLessonsByTeacherRequest.class, lessonController::getLessonsByTeacher);
        register("/getLessonById", IdRequest.class, lessonController::getLessonById);

        register("/addAttendance", AddAttendanceRequest.class, attendanceController::addAttendance);
        register("/editAttendance", EditAttendanceRequest.class, attendanceController::editAttendance);
        register("/deleteAttendance", IdRequest.class, attendanceController::deleteAttendance);
        register("/getAttendanceById", IdRequest.class, attendanceController::getAttendanceById);
        register("/getAttendanceByLesson", IdRequest.class, attendanceController::getAttendanceByLesson);
        register("/getAttendanceByStudent", IdRequest.class, attendanceController::getAttendanceByStudent);
    }

    private <T> void register(String path, Class<T> type, Function<T, ResponseEntity<?>> action) {
        var reader = mapper.readerFor(type).without(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
        routes.put(path, json -> {
            T request = reader.readValue(json);
            ResponseEntity<?> response = action.apply(request);
            return mapper.writeValueAsString(response);
        });
    }

    public String accept(String request) {
        if (routes.isEmpty()) {
            init();
        }

        String[] parts = (request == null ? "" : request.trim()).split("\\s+", 2);
        if (parts.length != 2 || !parts[1].startsWith("{")) {
            return error(HttpStatus.BAD_REQUEST, "Expected endpoint and JSON object");
        }

        var handler = routes.get(parts[0]);
        if (handler == null) {
            return error(HttpStatus.NOT_FOUND, "Unknown endpoint");
        }

        try {
            return handler.apply(parts[1]);
        } catch (JacksonException e) {
            return error(HttpStatus.BAD_REQUEST, "Invalid JSON request");
        } catch (RuntimeException e) {
            return error(HttpStatus.SERVER_ERROR, "Internal server error");
        }
    }

    private String error(HttpStatus status, String message) {
        CommonResponse<Void> body = new CommonResponse<>(status.getCode(), message, null);
        return mapper.writeValueAsString(new ResponseEntity<>(status, body));
    }

    public static void run() {
        Server server = new Server();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter writer = new PrintWriter(System.out, true);
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.println(server.accept(line));
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }
    }

    public AttendanceController getAttendanceController() {
        return attendanceController;
    }

    public GroupController getGroupController() {
        return groupController;
    }

    public LessonController getLessonController() {
        return lessonController;
    }

    public StudentController getStudentController() {
        return studentController;
    }

    public SubjectController getSubjectController() {
        return subjectController;
    }

    public TeacherController getTeacherController() {
        return teacherController;
    }
}
