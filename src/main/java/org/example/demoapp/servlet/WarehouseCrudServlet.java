package org.example.demoapp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.demoapp.entity.WarehouseEntity;
import org.example.demoapp.repository.EntityManagerProvider;
import org.example.demoapp.service.InventoryLogger;
import org.example.demoapp.service.LowStockAlertHandler;
import org.example.demoapp.service.WarehouseService;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@WebServlet("/warehouse")
public class WarehouseCrudServlet extends HttpServlet {

    private EntityManagerProvider emProvider;
    private WarehouseService service;
    private LowStockAlertHandler alertHandler;

    @Override
    public void init() {
        emProvider = new EntityManagerProvider();
        service = new WarehouseService(emProvider);
        
        // Register observers
        alertHandler = new LowStockAlertHandler();
        service.addObserver(alertHandler);
        service.addObserver(new InventoryLogger()); // Logs to console
    }

    @Override
    public void destroy() {
        if (emProvider != null) {
            emProvider.close();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Long editId = parseLong(request.getParameter("editId"));
        String error = null;
        if (request.getParameter("editId") != null && editId == null) {
            error = "Invalid warehouse id";
        }
        renderPage(request, response, editId, request.getParameter("message"), error, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String action = request.getParameter("action");

        if ("save".equals(action)) {
            handleSave(request, response);
        } else if ("delete".equals(action)) {
            handleDelete(request, response);
        } else {
            renderPage(request, response, null, null, "Unsupported action", null, null);
        }
    }

    private void handleSave(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        String product = trim(request.getParameter("product"));
        Integer quantity = parseInt(request.getParameter("quantity"));

        if (product.isBlank() || quantity == null) {
            WarehouseEntity editing = new WarehouseEntity(product, quantity != null ? quantity : 0);
            renderPage(request, response, id, null, "Product and quantity are required", editing, null);
            return;
        }

        // Clear previous alerts before save
        alertHandler.clearAlerts();

        try {
            String message;
            if (id == null) {
                service.saveInventory(new WarehouseEntity(product, quantity));
                message = "Warehouse item created";
            } else {
                WarehouseEntity entity = service.findInventoryById(id).orElse(null);
                if (entity == null) {
                    renderPage(request, response, id, null, "Warehouse item not found", null, null);
                    return;
                }
                entity.setProduct(product);
                entity.setQuantity(quantity);
                service.saveInventory(entity);
                message = "Warehouse item updated";
            }
            
            // Check for low stock warnings
            if (alertHandler.hasAlerts()) {
                String warning = String.join("; ", alertHandler.getAlerts());
                message = message + " | WARNING: " + warning;
            }
            
            redirectWithMessage(request, response, message);
        } catch (IllegalStateException e) {
            renderPage(request, response, id, null, e.getMessage(), null, null);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        if (id == null) {
            renderPage(request, response, null, null, "Invalid warehouse id", null, null);
            return;
        }
        try {
            service.deleteInventory(id);
            redirectWithMessage(request, response, "Warehouse item deleted");
        } catch (IllegalStateException e) {
            renderPage(request, response, null, null, e.getMessage(), null, null);
        }
    }

    private void renderPage(HttpServletRequest request, HttpServletResponse response,
                            Long editId, String message, String error, WarehouseEntity formData,
                            List<String> warnings) throws ServletException, IOException {
        List<WarehouseEntity> items;
        try {
            items = service.findAllInventory();
        } catch (IllegalStateException e) {
            request.setAttribute("items", Collections.emptyList());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/warehouse.jsp").forward(request, response);
            return;
        }

        // Check for low stock items
        List<String> lowStockWarnings = new java.util.ArrayList<>();
        for (WarehouseEntity item : items) {
            if (item.getQuantity() < 10) {
                lowStockWarnings.add(item.getProduct() + " (" + item.getQuantity() + " remaining)");
            }
        }

        WarehouseEntity editing = formData;
        if (editing == null && editId != null) {
            editing = service.findInventoryById(editId).orElse(null);
            if (editing == null && error == null) {
                error = "Warehouse item not found: " + editId;
            }
        }

        request.setAttribute("items", items);
        request.setAttribute("editing", editing);
        request.setAttribute("editId", editId);
        request.setAttribute("message", message);
        request.setAttribute("error", error);
        request.setAttribute("lowStockWarnings", lowStockWarnings);
        request.getRequestDispatcher("/warehouse.jsp").forward(request, response);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.sendRedirect(request.getContextPath() + "/warehouse?message=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Long.valueOf(value); } catch (NumberFormatException e) { return null; }
    }

    private Integer parseInt(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Integer.valueOf(value); } catch (NumberFormatException e) { return null; }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
