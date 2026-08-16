package org.example.demoapp.repository;

import org.example.demoapp.entity.WarehouseEntity;

public class WarehouseRepository extends AbstractJpaRepository<WarehouseEntity, Long> {

    public WarehouseRepository(EntityManagerProvider emProvider) {
        super(emProvider, WarehouseEntity.class);
    }

    @Override
    protected boolean isNew(WarehouseEntity entity) {
        return entity.getId() == null;
    }
}
