package org.example.demoapp.service;

import org.example.demoapp.WarehouseObserver;
import org.example.demoapp.entity.StorageObjectEntity;
import org.example.demoapp.entity.WarehouseEntity;

public class InventoryLogger implements WarehouseObserver {

    @Override
    public void onInventoryChanged(ChangeEvent<WarehouseEntity> event) {
        WarehouseEntity item = event.getEntity();
        System.out.println("[INVENTORY " + event.getType() + "] " 
                + item.getProduct() + " = " + item.getQuantity());
    }

    @Override
    public void onStorageObjectChanged(ChangeEvent<StorageObjectEntity> event) {
        StorageObjectEntity obj = event.getEntity();
        System.out.println("[OBJECT " + event.getType() + "] " 
                + obj.getName() + " (volume: " + obj.calculateCubicMetre() + " m³)");
    }

    @Override
    public void onLowStock(WarehouseEntity item, int threshold) {
        System.out.println("[LOW STOCK WARNING] " 
                + item.getProduct() + " has only " + item.getQuantity() 
                + " units (threshold: " + threshold + ")");
    }
}
