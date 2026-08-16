package org.example.demoapp.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class EntityManagerProvider {

    private static final String PERSISTENCE_UNIT = "default";

    private final EntityManagerFactory entityManagerFactory;

    //Initializes Hibernate by reading persistence.xml and building the SessionFactory.

    public EntityManagerProvider() {
        try {
            entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT);
        } catch (RuntimeException e) {
            throw new IllegalStateException("Failed to initialize Hibernate EntityManagerFactory", e);
        }
    }

    public EntityManager createEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    public void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
