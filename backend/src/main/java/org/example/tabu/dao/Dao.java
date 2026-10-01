package org.example.tabu.dao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Common CRUD contract implemented by every entity DAO. */
public interface Dao<T> {

    T create(T entity);

    Optional<T> findById(UUID id);

    List<T> findAll();

    T update(T entity);

    void delete(UUID id);
}
