package org.example.demoapp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.demoapp.entity.TruckEntity;
import org.example.demoapp.repository.EntityManagerProvider;
import org.example.demoapp.repository.TruckRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@WebServlet("/trucks")
public class TruckCrudServlet extends HttpServlet {

    private EntityManagerProvider emProvider;
    private TruckRepository repository;

    @Override
    public void init() {
        emProvider = new EntityManagerProvider();
        repository = new TruckRepository(emProvider);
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
            error = "Invalid truck id";
        }
        renderPage(request, response, editId, request.getParameter("message"), error, null);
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
            renderPage(request, response, null, null, "Unsupported action", null);
        }
    }

    private void handleSave(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        String numberPlate = trim(request.getParameter("numberPlate"));
        String assurance = trim(request.getParameter("assurance"));
        Integer tones = parseInt(request.getParameter("tones"));

        if (numberPlate.isBlank() || tones == null) {
            TruckEntity editing = new TruckEntity(tones != null ? tones : 0, numberPlate, assurance);
            renderPage(request, response, id, null, "Number plate and tones are required", editing);
            return;
        }

        try {
            if (id == null) {
                repository.save(new TruckEntity(tones, numberPlate, assurance));
                redirectWithMessage(request, response, "Truck created");
            } else {
                TruckEntity entity = repository.findById(id).orElse(null);
                if (entity == null) {
                    renderPage(request, response, id, null, "Truck not found", null);
                    return;
                }
                entity.setTones(tones);
                entity.setNumberPlate(numberPlate);
                entity.setAssurance(assurance);
                repository.save(entity);
                redirectWithMessage(request, response, "Truck updated");
            }
        } catch (IllegalStateException e) {
            renderPage(request, response, id, null, e.getMessage(), null);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        if (id == null) {
            renderPage(request, response, null, null, "Invalid truck id", null);
            return;
        }
        try {
            repository.delete(id);
            redirectWithMessage(request, response, "Truck deleted");
        } catch (IllegalStateException e) {
            renderPage(request, response, null, null, e.getMessage(), null);
        }
    }

    private void renderPage(HttpServletRequest request, HttpServletResponse response,
                            Long editId, String message, String error, TruckEntity formData) throws ServletException, IOException {
        List<TruckEntity> items;
        try {
            items = repository.findAll();
        } catch (IllegalStateException e) {
            request.setAttribute("items", Collections.emptyList());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/trucks.jsp").forward(request, response);
            return;
        }

        TruckEntity editing = formData;
        if (editing == null && editId != null) {
            editing = repository.findById(editId).orElse(null);
            if (editing == null && error == null) {
                error = "Truck not found: " + editId;
            }
        }

        request.setAttribute("items", items);
        request.setAttribute("editing", editing);
        request.setAttribute("editId", editId);
        request.setAttribute("message", message);
        request.setAttribute("error", error);
        request.getRequestDispatcher("/trucks.jsp").forward(request, response);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.sendRedirect(request.getContextPath() + "/trucks?message=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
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
