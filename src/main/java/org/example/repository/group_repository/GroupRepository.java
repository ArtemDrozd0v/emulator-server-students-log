package org.example.repository.group_repository;

import org.example.data_base.DataBase;
import org.example.exception.RepositoryException;
import org.example.entity.GroupEntity;

import java.util.List;

public class GroupRepository implements IGroupRepository {
    private final DataBase dataBase;

    public GroupRepository(DataBase dataBase) {
        this.dataBase = dataBase;
    }

    @Override
    public long create(GroupEntity group) {
        try {
            long id = dataBase.nextGroupId();

            GroupEntity savedGroup = new GroupEntity(
                    id,
                    group.getName(),
                    group.getCreatedAt(),
                    group.getUpdatedAt()
            );

            dataBase.getGroups().put(id, savedGroup);
            return id;
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute create for group", e);
        }
    }

    @Override
    public GroupEntity getById(long id) {
        try {
            return dataBase.getGroups().get(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getById for group", e);
        }
    }

    @Override
    public GroupEntity getByName(String name) {
        try {
            return dataBase.getGroups().values().stream()
                    .filter(group -> group.getName().equals(name))
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getByName for group", e);
        }
    }

    @Override
    public List<GroupEntity> getAll() {
        try {
            return dataBase.getGroups().values().stream().toList();
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute getAll for group", e);
        }
    }

    @Override
    public void update(GroupEntity group) {
        try {
            if (!dataBase.getGroups().containsKey(group.getId())) {
                throw new RepositoryException("Group not found");
            }
            dataBase.getGroups().put(group.getId(), group);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute update for group", e);
        }
    }

    @Override
    public void deleteById(long id) {
        try {
            if (!dataBase.getGroups().containsKey(id)) {
                throw new RepositoryException("Group not found");
            }
            dataBase.getGroups().remove(id);
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute deleteById for group", e);
        }
    }

    @Override
    public boolean findByName(String name) {
        try {
            return dataBase.getGroups().values().stream().anyMatch(group -> group.getName().equals(name));
        } catch (RuntimeException e) {
            throw new RepositoryException("Unable to execute findByName for group", e);
        }
    }
}
