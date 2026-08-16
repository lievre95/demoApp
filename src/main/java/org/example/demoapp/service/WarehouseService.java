package org.example.demoapp.service;

import org.example.demoapp.WarehouseObserver;
import org.example.demoapp.WarehouseObserver.ChangeEvent;
import org.example.demoapp.entity.StorageObjectEntity;
import org.example.demoapp.entity.WarehouseEntity;
import org.example.demoapp.repository.EntityManagerProvider;
import org.example.demoapp.repository.StorageObjectRepository;
import org.example.demoapp.repository.WarehouseRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WarehouseService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final WarehouseRepository warehouseRepository;
    private final StorageObjectRepository storageObjectRepository;
    private final List<WarehouseObserver> observers = new ArrayList<>();

    public WarehouseService(EntityManagerProvider emProvider) {
        this.warehouseRepository = new WarehouseRepository(emProvider);
        this.storageObjectRepository = new StorageObjectRepository(emProvider);
    }

    public void addObserver(WarehouseObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(WarehouseObserver observer) {
        observers.remove(observer);
    }

    public List<WarehouseEntity> findAllInventory() {
        return warehouseRepository.findAll();
    }

    public Optional<WarehouseEntity> findInventoryById(Long id) {
        return warehouseRepository.findById(id);
    }

    public WarehouseEntity saveInventory(WarehouseEntity item) {
        boolean isNew = item.getId() == null;
        WarehouseEntity saved = warehouseRepository.save(item);

        // Notify observers
        ChangeEvent.Type type = isNew ? ChangeEvent.Type.CREATED : ChangeEvent.Type.UPDATED;
        notifyInventoryChanged(new ChangeEvent<>(saved, type));

        // Check low stock
        if (saved.getQuantity() < LOW_STOCK_THRESHOLD) {
            notifyLowStock(saved, LOW_STOCK_THRESHOLD);
        }

        return saved;
    }

    public void deleteInventory(Long id) {
        Optional<WarehouseEntity> item = warehouseRepository.findById(id);
        warehouseRepository.delete(id);

        item.ifPresent(entity ->
            notifyInventoryChanged(new ChangeEvent<>(entity, ChangeEvent.Type.DELETED))
        );
    }

    public List<StorageObjectEntity> findAllStorageObjects() {
        return storageObjectRepository.findAll();
    }

    public Optional<StorageObjectEntity> findStorageObjectById(Long id) {
        return storageObjectRepository.findById(id);
    }

    public StorageObjectEntity saveStorageObject(StorageObjectEntity obj) {
        boolean isNew = obj.getId() == null;
        StorageObjectEntity saved = storageObjectRepository.save(obj);

        ChangeEvent.Type type = isNew ? ChangeEvent.Type.CREATED : ChangeEvent.Type.UPDATED;
        notifyStorageObjectChanged(new ChangeEvent<>(saved, type));

        return saved;
    }

    public void deleteStorageObject(Long id) {
        Optional<StorageObjectEntity> obj = storageObjectRepository.findById(id);
        storageObjectRepository.delete(id);

        obj.ifPresent(entity ->
            notifyStorageObjectChanged(new ChangeEvent<>(entity, ChangeEvent.Type.DELETED))
        );
    }

    private void notifyInventoryChanged(ChangeEvent<WarehouseEntity> event) {
        for (WarehouseObserver observer : observers) {
            observer.onInventoryChanged(event);
        }
    }

    private void notifyStorageObjectChanged(ChangeEvent<StorageObjectEntity> event) {
        for (WarehouseObserver observer : observers) {
            observer.onStorageObjectChanged(event);
        }
    }

    private void notifyLowStock(WarehouseEntity item, int threshold) {
        for (WarehouseObserver observer : observers) {
            observer.onLowStock(item, threshold);
        }
    }
}
