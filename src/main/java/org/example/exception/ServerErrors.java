package org.example.exception;

import org.example.response.HttpStatus;

public enum ServerErrors {
    GROUP_VALIDATION_ERROR(100, HttpStatus.BAD_REQUEST.getCode()),
    GROUP_ADD_ERROR(101, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    GROUP_EDIT_ERROR(102, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    GROUP_DELETE_ERROR(103, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    GROUP_GET_ERROR(104, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    GROUP_NOT_FOUND(106, HttpStatus.NOT_FOUND.getCode()),
    GROUP_IN_USE(107, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    GROUP_NAME_IN_USED(105, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),

    STUDENT_VALIDATION_ERROR(200, HttpStatus.BAD_REQUEST.getCode()),
    STUDENT_ADD_ERROR(201, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    STUDENT_EDIT_ERROR(202, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    STUDENT_DELETE_ERROR(203, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    STUDENT_GET_ERROR(204, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    STUDENT_NOT_FOUND(205, HttpStatus.NOT_FOUND.getCode()),
    STUDENT_IN_USE(206, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),

    TEACHER_VALIDATION_ERROR(300, HttpStatus.BAD_REQUEST.getCode()),
    TEACHER_ADD_ERROR(301, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    TEACHER_EDIT_ERROR(302, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    TEACHER_DELETE_ERROR(303, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    TEACHER_GET_ERROR(304, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    TEACHER_NOT_FOUND(305, HttpStatus.NOT_FOUND.getCode()),
    TEACHER_IN_USE(306, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),

    SUBJECT_VALIDATION_ERROR(400, HttpStatus.BAD_REQUEST.getCode()),
    SUBJECT_ADD_ERROR(401, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    SUBJECT_EDIT_ERROR(402, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    SUBJECT_DELETE_ERROR(403, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    SUBJECT_GET_ERROR(404, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    SUBJECT_NAME_IN_USED(405, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    SUBJECT_NOT_FOUND(406, HttpStatus.NOT_FOUND.getCode()),
    SUBJECT_IN_USE(407, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),

    LESSON_VALIDATION_ERROR(500, HttpStatus.BAD_REQUEST.getCode()),
    LESSON_ADD_ERROR(501, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    LESSON_EDIT_ERROR(502, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    LESSON_DELETE_ERROR(503, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    LESSON_GET_ERROR(504, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    LESSON_NOT_FOUND(505, HttpStatus.NOT_FOUND.getCode()),
    LESSON_IN_USE(506, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),

    ATTENDANCE_VALIDATION_ERROR(600, HttpStatus.BAD_REQUEST.getCode()),
    ATTENDANCE_ADD_ERROR(601, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    ATTENDANCE_EDIT_ERROR(602, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    ATTENDANCE_DELETE_ERROR(603, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    ATTENDANCE_GET_ERROR(604, HttpStatus.UNPROCESSABLE_ENTITY.getCode()),
    ATTENDANCE_NOT_FOUND(605, HttpStatus.NOT_FOUND.getCode());

    final int code;
    final int httpStatusCode;

    ServerErrors(int code, int httpStatusCode) {
        this.code = code;
        this.httpStatusCode = httpStatusCode;
    }

    public static HttpStatus getHttpStatus(int errorCode) {
        for (ServerErrors error : values()) {
            if (error.code == errorCode) {
                for (HttpStatus status : HttpStatus.values()) {
                    if (status.getCode() == error.httpStatusCode) {
                        return status;
                    }
                }
            }
        }
        return HttpStatus.UNPROCESSABLE_ENTITY;
    }

    public int getCode() {
        return code;
    }

    public int getHttpStatusCode() {
        return httpStatusCode;
    }
}

