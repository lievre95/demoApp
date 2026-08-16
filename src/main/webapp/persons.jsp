<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.demoapp.jsf.PersonRow" %>
<%!
    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
%>
<%
    List<PersonRow> persons = (List<PersonRow>) request.getAttribute("persons");
    if (persons == null) {
        persons = Collections.emptyList();
    }
    PersonRow editingPerson = (PersonRow) request.getAttribute("editingPerson");
    String message = (String) request.getAttribute("message");
    String error = (String) request.getAttribute("error");
    boolean editing = editingPerson != null && editingPerson.getId() != null;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Person CRUD</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem; }
        .grid { display: grid; grid-template-columns: 130px 1fr; gap: 0.6rem 1rem; max-width: 540px; }
        .actions { margin-top: 1rem; display: flex; gap: 0.5rem; align-items: center; }
        table { border-collapse: collapse; margin-top: 2rem; width: 100%; max-width: 900px; }
        th, td { border: 1px solid #ccc; padding: 0.6rem; text-align: left; }
        th { background: #f5f5f5; }
        .message { margin: 1rem 0; color: #0a6e31; }
        .error { margin: 1rem 0; color: #b30000; }
        .inline-form { display: inline-block; margin: 0; }
        .link-button { border: none; background: none; color: #0457c8; cursor: pointer; text-decoration: underline; padding: 0; }
    </style>
</head>
<body>
<h2>Person CRUD (Servlets)</h2>
<p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>

<% if (message != null && !message.isBlank()) { %>
<div class="message"><%= escapeHtml(message) %></div>
<% } %>
<% if (error != null && !error.isBlank()) { %>
<div class="error"><%= escapeHtml(error) %></div>
<% } %>

<form method="post" action="<%= request.getContextPath() %>/persons">
    <input type="hidden" name="action" value="save">
    <% if (editing) { %>
    <input type="hidden" name="id" value="<%= editingPerson.getId() %>">
    <% } %>

    <div class="grid">
        <label for="firstName">First name</label>
        <input id="firstName" name="firstName" type="text" required
               value="<%= editingPerson == null ? "" : escapeHtml(editingPerson.getFirstName()) %>">

        <label for="lastName">Last name</label>
        <input id="lastName" name="lastName" type="text" required
               value="<%= editingPerson == null ? "" : escapeHtml(editingPerson.getLastName()) %>">

        <label for="email">Email</label>
        <input id="email" name="email" type="email" required
               value="<%= editingPerson == null ? "" : escapeHtml(editingPerson.getEmail()) %>">
    </div>

    <div class="actions">
        <button type="submit"><%= editing ? "Update" : "Create" %></button>
        <a href="<%= request.getContextPath() %>/persons">Clear</a>
    </div>
</form>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>First name</th>
        <th>Last name</th>
        <th>Email</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <% for (PersonRow person : persons) { %>
    <tr>
        <td><%= person.getId() %></td>
        <td><%= escapeHtml(person.getFirstName()) %></td>
        <td><%= escapeHtml(person.getLastName()) %></td>
        <td><%= escapeHtml(person.getEmail()) %></td>
        <td>
            <a href="<%= request.getContextPath() %>/persons?editId=<%= person.getId() %>">Edit</a>
            <form class="inline-form" method="post" action="<%= request.getContextPath() %>/persons">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= person.getId() %>">
                <button type="submit" class="link-button">Delete</button>
            </form>
        </td>
    </tr>
    <% } %>
    </tbody>
</table>
</body>
</html>
