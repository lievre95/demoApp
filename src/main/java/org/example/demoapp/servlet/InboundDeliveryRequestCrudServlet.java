package org.example.demoapp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.demoapp.entity.InboundDeliveryRequestEntity;
import org.example.demoapp.repository.EntityManagerProvider;
import org.example.demoapp.repository.InboundDeliveryRequestRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

@WebServlet("/deliveries")
public class InboundDeliveryRequestCrudServlet extends HttpServlet {

    private EntityManagerProvider emProvider;
    private InboundDeliveryRequestRepository repository;

    @Override
    public void init() {
        emProvider = new EntityManagerProvider();
        repository = new InboundDeliveryRequestRepository(emProvider);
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
            error = "Invalid delivery id";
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
        String carrier = trim(request.getParameter("carrier"));
        String companyName = trim(request.getParameter("companyName"));
        String goods = trim(request.getParameter("goods"));
        LocalDate deliveryDate = parseDate(request.getParameter("deliveryDate"));
        Double price = parseDouble(request.getParameter("price"));

        if (carrier.isBlank() || companyName.isBlank() || price == null) {
            InboundDeliveryRequestEntity editing = new InboundDeliveryRequestEntity(
                    carrier, companyName, goods, deliveryDate, price != null ? price : 0.0);
            renderPage(request, response, id, null, "Carrier, company name and price are required", editing);
            return;
        }

        try {
            if (id == null) {
                repository.save(new InboundDeliveryRequestEntity(carrier, companyName, goods, deliveryDate, price));
                redirectWithMessage(request, response, "Delivery request created");
            } else {
                InboundDeliveryRequestEntity entity = repository.findById(id).orElse(null);
                if (entity == null) {
                    renderPage(request, response, id, null, "Delivery request not found", null);
                    return;
                }
                entity.setCarrier(carrier);
                entity.setCompanyName(companyName);
                entity.setGoods(goods);
                entity.setDeliveryDate(deliveryDate);
                entity.setPrice(price);
                repository.save(entity);
                redirectWithMessage(request, response, "Delivery request updated");
            }
        } catch (IllegalStateException e) {
            renderPage(request, response, id, null, e.getMessage(), null);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        if (id == null) {
            renderPage(request, response, null, null, "Invalid delivery id", null);
            return;
        }
        try {
            repository.delete(id);
            redirectWithMessage(request, response, "Delivery request deleted");
        } catch (IllegalStateException e) {
            renderPage(request, response, null, null, e.getMessage(), null);
        }
    }

    private void renderPage(HttpServletRequest request, HttpServletResponse response,
                            Long editId, String message, String error, InboundDeliveryRequestEntity formData) throws ServletException, IOException {
        List<InboundDeliveryRequestEntity> items;
        try {
            items = repository.findAll();
        } catch (IllegalStateException e) {
            request.setAttribute("items", Collections.emptyList());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/deliveries.jsp").forward(request, response);
            return;
        }

        InboundDeliveryRequestEntity editing = formData;
        if (editing == null && editId != null) {
            editing = repository.findById(editId).orElse(null);
            if (editing == null && error == null) {
                error = "Delivery request not found: " + editId;
            }
        }

        request.setAttribute("items", items);
        request.setAttribute("editing", editing);
        request.setAttribute("editId", editId);
        request.setAttribute("message", message);
        request.setAttribute("error", error);
        request.getRequestDispatcher("/deliveries.jsp").forward(request, response);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.sendRedirect(request.getContextPath() + "/deliveries?message=" + URLEncoder.encode(message, StandardCharsets.UTF_8));
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Long.valueOf(value); } catch (NumberFormatException e) { return null; }
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Double.valueOf(value); } catch (NumberFormatException e) { return null; }
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try { return LocalDate.parse(value); } catch (DateTimeParseException e) { return null; }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
