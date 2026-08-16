package org.example.demoapp.service;

import org.example.demoapp.WarehouseObserver;
import org.example.demoapp.entity.WarehouseEntity;

import java.util.ArrayList;
import java.util.List;

public class LowStockAlertHandler implements WarehouseObserver {

    private final List<String> alerts = new ArrayList<>();

    @Override
    public void onLowStock(WarehouseEntity item, int threshold) {
        String alert = "Product '" + item.getProduct() + "' is low on stock: " 
                + item.getQuantity() + " remaining (min: " + threshold + ")";
        alerts.add(alert);
    }

    public List<String> getAlerts() {
        return new ArrayList<>(alerts);
    }

    public void clearAlerts() {
        alerts.clear();
    }

    public boolean hasAlerts() {
        return !alerts.isEmpty();
    }
}
