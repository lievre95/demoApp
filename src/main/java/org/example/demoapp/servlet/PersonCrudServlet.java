package org.example.demoapp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.demoapp.jsf.PersonEntity;
import org.example.demoapp.jsf.PersonRow;
import org.example.demoapp.repository.EntityManagerProvider;
import org.example.demoapp.repository.PersonRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@WebServlet("/persons")
public class PersonCrudServlet extends HttpServlet {

    private EntityManagerProvider emProvider;
    private PersonRepository repository;

    @Override
    public void init() {
        emProvider = new EntityManagerProvider();
        repository = new PersonRepository(emProvider);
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
            error = "Invalid person id";
        }
        renderPage(request, response, editId, request.getParameter("message"), error, null, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            renderPage(request, response, null, null, "Action is required", null, null, null);
            return;
        }

        if ("save".equals(action)) {
            handleSave(request, response);
            return;
        }

        if ("delete".equals(action)) {
            handleDelete(request, response);
            return;
        }

        renderPage(request, response, null, null, "Unsupported action: " + action, null, null, null);
    }

    private void handleSave(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String idParam = request.getParameter("id");
        Long id = parseLong(idParam);
        if (idParam != null && !idParam.isBlank() && id == null) {
            renderPage(request, response, null, null, "Invalid person id", null, null, null);
            return;
        }

        String firstName = trim(request.getParameter("firstName"));
        String lastName = trim(request.getParameter("lastName"));
        String email = trim(request.getParameter("email"));

        if (firstName.isBlank() || lastName.isBlank() || email.isBlank()) {
            renderPage(request, response, id, null, "First name, last name and email are required", firstName, lastName, email);
            return;
        }

        try {
            if (id == null) {
                PersonEntity person = new PersonEntity(firstName, lastName, email);
                repository.save(person);
                redirectWithMessage(request, response, "Person created");
            } else {
                PersonEntity person = repository.findById(id).orElse(null);
                if (person == null) {
                    renderPage(request, response, id, null, "Person not found: " + id, firstName, lastName, email);
                    return;
                }
                person.setFirstName(firstName);
                person.setLastName(lastName);
                person.setEmail(email);
                repository.save(person);
                redirectWithMessage(request, response, "Person updated");
            }
        } catch (IllegalStateException e) {
            renderPage(request, response, id, null, e.getMessage(), firstName, lastName, email);
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        Long id = parseLong(request.getParameter("id"));
        if (id == null) {
            renderPage(request, response, null, null, "Invalid person id", null, null, null);
            return;
        }

        try {
            repository.delete(id);
            redirectWithMessage(request, response, "Person deleted");
        } catch (IllegalStateException e) {
            renderPage(request, response, null, null, e.getMessage(), null, null, null);
        }
    }

    private void renderPage(HttpServletRequest request,
                            HttpServletResponse response,
                            Long editId,
                            String message,
                            String error,
                            String firstName,
                            String lastName,
                            String email) throws ServletException, IOException {
        List<PersonRow> persons;
        try {
            List<PersonEntity> entities = repository.findAll();
            persons = new ArrayList<>(entities.size());
            for (PersonEntity e : entities) {
                persons.add(new PersonRow(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail()));
            }
        } catch (IllegalStateException e) {
            request.setAttribute("persons", Collections.emptyList());
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/persons.jsp").forward(request, response);
            return;
        }

        PersonRow editingPerson = null;
        if (editId != null) {
            for (PersonRow person : persons) {
                if (editId.equals(person.getId())) {
                    editingPerson = new PersonRow(person.getId(), person.getFirstName(), person.getLastName(), person.getEmail());
                    break;
                }
            }

            if (editingPerson == null && firstName != null) {
                editingPerson = new PersonRow(editId, firstName, lastName, email);
            } else if (editingPerson == null && error == null) {
                error = "Person not found: " + editId;
            }
        } else if (firstName != null) {
            editingPerson = new PersonRow(null, firstName, lastName, email);
        }

        request.setAttribute("persons", persons);
        request.setAttribute("editingPerson", editingPerson);
        request.setAttribute("message", message);
        request.setAttribute("error", error);
        request.getRequestDispatcher("/persons.jsp").forward(request, response);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/persons?message=" + encoded);
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
