package org.example.demoapp.repository;

import org.example.demoapp.jsf.PersonEntity;

public class PersonRepository extends AbstractJpaRepository<PersonEntity, Long> {

    public PersonRepository(EntityManagerProvider emProvider) {
        super(emProvider, PersonEntity.class);
    }

    @Override
    protected boolean isNew(PersonEntity entity) {
        return entity.getId() == null;
    }
}
