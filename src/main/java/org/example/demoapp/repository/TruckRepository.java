package org.example.demoapp.repository;

import org.example.demoapp.entity.TruckEntity;

public class TruckRepository extends AbstractJpaRepository<TruckEntity, Long> {

    public TruckRepository(EntityManagerProvider emProvider) {
        super(emProvider, TruckEntity.class);
    }

    @Override
    protected boolean isNew(TruckEntity entity) {
        return entity.getId() == null;
    }
}
