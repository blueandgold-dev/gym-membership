package com.example.gymmembership.architecture.base;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

public class BaseRepositoryImpl<T, ID>
        extends SimpleJpaRepository<T, ID>
        implements BaseRepository<T, ID> {

    private final JpaEntityInformation<T, ?> entityInformation;

    public BaseRepositoryImpl(
            JpaEntityInformation<T, ?> entityInformation,
            EntityManager entityManager) {

        super(entityInformation, entityManager);
        this.entityInformation = entityInformation;
    }

    @Override
    public T getRequired(ID id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        entityInformation.getJavaType().getSimpleName() + " not found: " + id
                ));
    }
}
