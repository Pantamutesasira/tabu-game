package org.example.tabu.exception;

import java.util.UUID;

/** Thrown when an update/delete/lookup targets an id that doesn't exist. */
public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException(String entityName, UUID id) {
        super(entityName + " with id " + id + " does not exist");
    }
}
