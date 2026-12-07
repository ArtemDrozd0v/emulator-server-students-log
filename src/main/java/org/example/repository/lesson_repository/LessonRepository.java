package org.example.repository.lesson_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.LessonEntity;

import java.util.Comparator;
import java.util.List;

public class LessonRepository implements ILessonRepository {
    private final DataBase dataBase;

    public LessonRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(LessonEntity lesson) {
        try {
            long id = dataBase.nextLessonId();

            LessonEntity savedLesson = new LessonEntity(
                    id,
                    lesson.getSubjectId(),
                    lesson.getTeacherId(),
                    List.copyOf(lesson.getGroupsId()),
                    lesson.getDate(),
                    lesson.getLessonNumber(),
                    lesson.getCreatedAt(),
                    lesson.getUpdatedAt()
            );

            dataBase.getLessons().put(id, savedLesson);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for lesson", e);
        }
    }

    @Override
    public LessonEntity getById(long id) {
        try {
            return dataBase.getLessons().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for lesson", e);
        }
    }

    @Override
    public List<LessonEntity> getAll(String startDate, String endDate) {
        try {
            return dataBase.getLessons().values().stream()
                    .filter(lesson -> lesson.getDate().compareTo(startDate) >= 0
                            && lesson.getDate().compareTo(endDate) <= 0)
                    .sorted(Comparator.comparing(LessonEntity::getDate)
                            .thenComparingInt(LessonEntity::getLessonNumber))
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for lesson", e);
        }
    }

    @Override
    public List<LessonEntity> getLessonsByGroup(String startDate, String endDate, long groupId) {
        try {
            return dataBase.getLessons().values().stream()
                    .filter(lesson -> lesson.getDate().compareTo(startDate) >= 0
                            && lesson.getDate().compareTo(endDate) <= 0)
                    .filter(lesson -> lesson.getGroupsId().contains(groupId))
                    .sorted(Comparator.comparing(LessonEntity::getDate)
                            .thenComparingInt(LessonEntity::getLessonNumber))
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getLessonsByGroup for lesson", e);
        }
    }

    @Override
    public List<LessonEntity> getLessonsByTeacher(String startDate, String endDate, long teacherId) {
        try {
            return dataBase.getLessons().values().stream()
                    .filter(lesson -> lesson.getDate().compareTo(startDate) >= 0
                            && lesson.getDate().compareTo(endDate) <= 0)
                    .filter(lesson -> lesson.getTeacherId() == teacherId)
                    .sorted(Comparator.comparing(LessonEntity::getDate)
                            .thenComparingInt(LessonEntity::getLessonNumber))
                    .toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getLessonsByTeacher for lesson", e);
        }
    }

    @Override
    public boolean existsByGroupId(long groupId) {
        try {
            return dataBase.getLessons().values().stream().anyMatch(lesson -> lesson.getGroupsId().contains(groupId));
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute existsByGroupId for lesson", e);
        }
    }

    @Override
    public boolean existsByTeacherId(long teacherId) {
        try {
            return dataBase.getLessons().values().stream().anyMatch(lesson -> lesson.getTeacherId() == teacherId);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute existsByTeacherId for lesson", e);
        }
    }

    @Override
    public boolean existsBySubjectId(long subjectId) {
        try {
            return dataBase.getLessons().values().stream().anyMatch(lesson -> lesson.getSubjectId() == subjectId);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute existsBySubjectId for lesson", e);
        }
    }

    @Override
    public void update(LessonEntity lesson) {
        try {
            if (!dataBase.getLessons().containsKey(lesson.getId())) {
                throw new RepositoryException("Lesson not found");
            }
            dataBase.getLessons().put(lesson.getId(), lesson);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for lesson", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getLessons().containsKey(id)) {
                throw new RepositoryException("Lesson not found");
            }
            dataBase.getLessons().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for lesson", e);
        }
    }
}
