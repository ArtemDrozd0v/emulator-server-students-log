package org.example.repository.student_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.StudentEntity;
import org.example.model.StudentStatus;

import java.util.List;

public class StudentRepository implements IStudentRepository {
    private final DataBase dataBase;

    public StudentRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(StudentEntity student) {
        try {
            long id = dataBase.nextStudentId();

            StudentEntity newStudent = new StudentEntity(
                    id,
                    student.getLastName(),
                    student.getFirstName(),
                    student.getMiddleName(),
                    student.getGroupId(),
                    student.getStatus(),
                    student.getCreatedAt(),
                    student.getUpdatedAt()
            );

            dataBase.getStudents().put(id, newStudent);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for student", e);
        }
    }

    @Override
    public StudentEntity getById(long id) {
        try {
            return dataBase.getStudents().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for student", e);
        }
    }

    @Override
    public List<StudentEntity> getAll() {
        try {
            return dataBase.getStudents().values().stream().toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for student", e);
        }
    }

    @Override
    public List<StudentEntity> getByGroupId(long groupId) {
        try {
            return dataBase.getStudents()
                    .values().stream()
                    .filter(student -> student.getGroupId() == groupId)
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getByGroupId for student", e);
        }
    }

    @Override
    public List<StudentEntity> getByStatus(String status) {
        try {
            return dataBase.getStudents().values().stream()
                    .filter(student -> student.getStatus().equals(StudentStatus.valueOf(status.trim().toUpperCase())))
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getByStatus for student", e);
        }
    }

    @Override
    public void update(StudentEntity student) {
        try {
            if (!dataBase.getStudents().containsKey(student.getId())) {
                throw new RepositoryException("Student not found");
            }
            dataBase.getStudents().put(student.getId(), student);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for student", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getStudents().containsKey(id)) {
                throw new RepositoryException("Student not found");
            }
            dataBase.getStudents().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for student", e);
        }
    }
}
