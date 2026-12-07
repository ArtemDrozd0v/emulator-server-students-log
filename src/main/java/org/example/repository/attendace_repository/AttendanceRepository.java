package org.example.repository.attendace_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.AttendanceEntity;

import java.util.List;

public class AttendanceRepository implements IAttendanceRepository {
    private final DataBase dataBase;

    public AttendanceRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(AttendanceEntity attendance) {
        try {
            long id = dataBase.nextAttendanceId();

            AttendanceEntity savedAttendance = new AttendanceEntity(
                    id,
                    attendance.getLessonId(),
                    attendance.getStudentId(),
                    attendance.getStatus(),
                    attendance.getCreatedAt(),
                    attendance.getUpdatedAt()
            );

            dataBase.getAttendances().put(id, savedAttendance);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for attendance", e);
        }
    }

    @Override
    public AttendanceEntity getById(long id) {
        try {
            return dataBase.getAttendances().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for attendance", e);
        }
    }

    @Override
    public List<AttendanceEntity> getAll() {
        try {
            return dataBase.getAttendances().values().stream().toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for attendance", e);
        }
    }

    @Override
    public List<AttendanceEntity> getByLessonId(long lessonId) {
        try {
            return dataBase.getAttendances().values().stream()
                    .filter(attendance -> attendance.getLessonId() == lessonId)
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getByLessonId for attendance", e);
        }
    }

    @Override
    public List<AttendanceEntity> getByStudentId(long studentId) {
        try {
            return dataBase.getAttendances().values().stream()
                    .filter(attendance -> attendance.getStudentId() == studentId)
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getByStudentId for attendance", e);
        }
    }

    @Override
    public void update(AttendanceEntity attendance) {
        try {
            if (!dataBase.getAttendances().containsKey(attendance.getId())) {
                throw new RepositoryException("Attendance not found");
            }
            dataBase.getAttendances().put(attendance.getId(), attendance);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for attendance", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getAttendances().containsKey(id)) {
                throw new RepositoryException("Attendance not found");
            }
            dataBase.getAttendances().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for attendance", e);
        }
    }
}
