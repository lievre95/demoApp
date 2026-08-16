package org.example.demoapp.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public abstract class AbstractJpaRepository<T, ID> implements CrudRepository<T, ID> { // <T> entity type, <ID> primary key type

    private final EntityManagerProvider emProvider;
    private final Class<T> entityClass;

    protected AbstractJpaRepository(EntityManagerProvider emProvider, Class<T> entityClass) {
        this.emProvider = emProvider; //shared EntityManagerFactory wrapper
        this.entityClass = entityClass; // JPA entity class
    }

    @Override
    public List<T> findAll() {
        EntityManager em = emProvider.createEntityManager();
        try {
            // JPQL uses entity class name, not table name
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
            TypedQuery<T> query = em.createQuery(jpql, entityClass);
            return query.getResultList();
        } catch (PersistenceException e) {
            throw new IllegalStateException("Failed to load " + entityClass.getSimpleName() + " list", e);
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        EntityManager em = emProvider.createEntityManager();
        try {
            T entity = em.find(entityClass, id);
            return Optional.ofNullable(entity);
        } finally {
            em.close();
        }
    }

    @Override
    public T save(T entity) {
        return executeInTransaction(em -> {
            if (isNew(entity)) {
                // New entity: INSERT
                em.persist(entity);
                return entity;
            } else {
                // Existing entity: UPDATE (merge returns the managed instance)
                return em.merge(entity);
            }
        }, "Failed to save " + entityClass.getSimpleName());
    }

    @Override
    public void delete(ID id) {
        executeInTransaction(em -> {
            T entity = em.find(entityClass, id);
            if (entity == null) {
                throw new EntityNotFoundException(entityClass.getSimpleName() + " not found: " + id);
            }
            em.remove(entity);
            return null;
        }, "Failed to delete " + entityClass.getSimpleName() + " id=" + id);
    }

    protected abstract boolean isNew(T entity);

    protected <R> R executeInTransaction(EntityAction<R> action, String errorMessage) {
        EntityManager em = emProvider.createEntityManager();
        try {
            em.getTransaction().begin();
            R result = action.apply(em);
            em.getTransaction().commit();
            return result;
        } catch (EntityNotFoundException e) {
            rollback(em);
            throw new IllegalStateException(e.getMessage(), e);
        } catch (PersistenceException e) {
            rollback(em);
            throw new IllegalStateException(errorMessage, e);
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    private void rollback(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    @FunctionalInterface
    protected interface EntityAction<R> {
        R apply(EntityManager em);
    }
}
