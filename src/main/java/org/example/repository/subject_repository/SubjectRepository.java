package org.example.repository.subject_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.SubjectEntity;

import java.util.List;

public class SubjectRepository implements ISubjectRepository {
    private final DataBase dataBase;

    public SubjectRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(SubjectEntity subject) {
        try {
            long id = dataBase.nextSubjectId();

            SubjectEntity savedSubject = new SubjectEntity(
                    id,
                    subject.getName(),
                    subject.getCreatedAt(),
                    subject.getUpdatedAt()
            );

            dataBase.getSubjects().put(id, savedSubject);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for subject", e);
        }
    }

    @Override
    public SubjectEntity getById(long id) {
        try {
            return dataBase.getSubjects().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for subject", e);
        }
    }

    @Override
    public List<SubjectEntity> getAll() {
        try {
            return dataBase.getSubjects().values().stream().toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for subject", e);
        }
    }

    @Override
    public void update(SubjectEntity subject) {
        try {
            if (!dataBase.getSubjects().containsKey(subject.getId())) {
                throw new RepositoryException("Subject not found");
            }
            dataBase.getSubjects().put(subject.getId(), subject);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for subject", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getSubjects().containsKey(id)) {
                throw new RepositoryException("Subject not found");
            }
            dataBase.getSubjects().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for subject", e);
        }
    }
}
