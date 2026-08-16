package org.example.demoapp.repository;

import org.example.demoapp.entity.InboundDeliveryRequestEntity;


public class InboundDeliveryRequestRepository extends AbstractJpaRepository<InboundDeliveryRequestEntity, Long> {

    public InboundDeliveryRequestRepository(EntityManagerProvider emProvider) {
        super(emProvider, InboundDeliveryRequestEntity.class);
    }

    @Override
    protected boolean isNew(InboundDeliveryRequestEntity entity) {
        return entity.getId() == null;
    }
}
