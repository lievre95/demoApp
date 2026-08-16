<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.demoapp.entity.StorageObjectEntity" %>
<%!
    private String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    List<StorageObjectEntity> items = (List<StorageObjectEntity>) request.getAttribute("items");
    if (items == null) items = Collections.emptyList();
    StorageObjectEntity editing = (StorageObjectEntity) request.getAttribute("editing");
    Long editId = (Long) request.getAttribute("editId");
    String message = (String) request.getAttribute("message");
    String error = (String) request.getAttribute("error");
    boolean isEdit = editing != null && editing.getId() != null;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Storage Objects</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem; }
        .grid { display: grid; grid-template-columns: 130px 1fr; gap: 0.6rem 1rem; max-width: 540px; }
        .actions { margin-top: 1rem; display: flex; gap: 0.5rem; }
        table { border-collapse: collapse; margin-top: 2rem; width: 100%; max-width: 900px; }
        th, td { border: 1px solid #ccc; padding: 0.6rem; text-align: left; }
        th { background: #f5f5f5; }
        .message { margin: 1rem 0; color: #0a6e31; }
        .error { margin: 1rem 0; color: #b30000; }
        .inline-form { display: inline-block; margin: 0; }
        .link-button { border: none; background: none; color: #0457c8; cursor: pointer; text-decoration: underline; padding: 0; }
        .hint { font-size: 0.85em; color: #666; }
    </style>
</head>
<body>
<h2>Storage Objects</h2>
<p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>

<% if (message != null && !message.isBlank()) { %>
<div class="message"><%= esc(message) %></div>
<% } %>
<% if (error != null && !error.isBlank()) { %>
<div class="error"><%= esc(error) %></div>
<% } %>

<form method="post" action="<%= request.getContextPath() %>/objects">
    <input type="hidden" name="action" value="save">
    <% if (isEdit) { %>
    <input type="hidden" name="id" value="<%= editing.getId() %>">
    <% } %>

    <div class="grid">
        <label for="name">Name</label>
        <input id="name" name="name" type="text" required
               value="<%= editing == null ? "" : esc(editing.getName()) %>">

        <label for="dimensions">Dimensions</label>
        <div>
            <input id="dimensions" name="dimensions" type="text"
                   value="<%= editing == null ? "" : esc(editing.getDimensions()) %>">
            <div class="hint">Format: width,height,depth (e.g., 10,20,30)</div>
        </div>
    </div>

    <div class="actions">
        <button type="submit"><%= isEdit ? "Update" : "Create" %></button>
        <a href="<%= request.getContextPath() %>/objects">Clear</a>
    </div>
</form>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Dimensions</th>
        <th>Volume (m³)</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <% for (StorageObjectEntity item : items) { %>
    <tr>
        <td><%= item.getId() %></td>
        <td><%= esc(item.getName()) %></td>
        <td><%= esc(item.getDimensions()) %></td>
        <td><%= item.calculateCubicMetre() %></td>
        <td>
            <a href="<%= request.getContextPath() %>/objects?editId=<%= item.getId() %>">Edit</a>
            <form class="inline-form" method="post" action="<%= request.getContextPath() %>/objects">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="id" value="<%= item.getId() %>">
                <button type="submit" class="link-button">Delete</button>
            </form>
        </td>
    </tr>
    <% } %>
    </tbody>
</table>
</body>
</html>
