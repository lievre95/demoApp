package org.example.demoapp.repository;

import org.example.demoapp.entity.StorageObjectEntity;

public class StorageObjectRepository extends AbstractJpaRepository<StorageObjectEntity, Long> {

    public StorageObjectRepository(EntityManagerProvider emProvider) {
        super(emProvider, StorageObjectEntity.class);
    }

    @Override
    protected boolean isNew(StorageObjectEntity entity) {
        return entity.getId() == null;
    }
}
