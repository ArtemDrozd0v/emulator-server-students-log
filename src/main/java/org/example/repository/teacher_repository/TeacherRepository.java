package org.example.repository.teacher_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.TeacherEntity;

import java.util.List;

public class TeacherRepository implements ITeacherRepository {
    private final DataBase dataBase;

    public TeacherRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(TeacherEntity teacher) {
        try {
            long id = dataBase.nextTeacherId();

            TeacherEntity savedTeacher = new TeacherEntity(
                    id,
                    teacher.getLastName(),
                    teacher.getFirstName(),
                    teacher.getMiddleName(),
                    teacher.getCreatedAt(),
                    teacher.getUpdatedAt()
            );

            dataBase.getTeachers().put(id, savedTeacher);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for teacher", e);
        }
    }

    @Override
    public TeacherEntity getById(long id) {
        try {
            return dataBase.getTeachers().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for teacher", e);
        }
    }

    @Override
    public List<TeacherEntity> getAll() {
        try {
            return dataBase.getTeachers().values().stream().toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for teacher", e);
        }
    }

    @Override
    public void update(TeacherEntity teacher) {
        try {
            if (!dataBase.getTeachers().containsKey(teacher.getId())) {
                throw new RepositoryException("Teacher not found");
            }
            dataBase.getTeachers().put(teacher.getId(), teacher);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for teacher", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getTeachers().containsKey(id)) {
                throw new RepositoryException("Teacher not found");
            }
            dataBase.getTeachers().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for teacher", e);
        }
    }
}
