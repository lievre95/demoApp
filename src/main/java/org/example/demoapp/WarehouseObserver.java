package org.example.demoapp;

import org.example.demoapp.entity.StorageObjectEntity;
import org.example.demoapp.entity.WarehouseEntity;

public interface WarehouseObserver {

    default void onInventoryChanged(ChangeEvent<WarehouseEntity> event) {}

    default void onStorageObjectChanged(ChangeEvent<StorageObjectEntity> event) {}

    default void onLowStock(WarehouseEntity item, int threshold) {}

    class ChangeEvent<T> {
        public enum Type { CREATED, UPDATED, DELETED }

        private final T entity;
        private final Type type;

        public ChangeEvent(T entity, Type type) {
            this.entity = entity;
            this.type = type;
        }

        public T getEntity() { return entity; }
        public Type getType() { return type; }
    }
}

