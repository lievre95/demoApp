<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.demoapp.entity.WarehouseEntity" %>
<%!
    private String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    List<WarehouseEntity> items = (List<WarehouseEntity>) request.getAttribute("items");
    if (items == null) items = Collections.emptyList();
    List<String> lowStockWarnings = (List<String>) request.getAttribute("lowStockWarnings");
    if (lowStockWarnings == null) lowStockWarnings = Collections.emptyList();
    WarehouseEntity editing = (WarehouseEntity) request.getAttribute("editing");
    Long editId = (Long) request.getAttribute("editId");
    String message = (String) request.getAttribute("message");
    String error = (String) request.getAttribute("error");
    boolean isEdit = editing != null && editing.getId() != null;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Warehouse</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem; }
        .grid { display: grid; grid-template-columns: 130px 1fr; gap: 0.6rem 1rem; max-width: 540px; }
        .actions { margin-top: 1rem; display: flex; gap: 0.5rem; }
        table { border-collapse: collapse; margin-top: 2rem; width: 100%; max-width: 900px; }
        th, td { border: 1px solid #ccc; padding: 0.6rem; text-align: left; }
        th { background: #f5f5f5; }
        .message { margin: 1rem 0; color: #0a6e31; }
        .error { margin: 1rem 0; color: #b30000; }
        .warning { margin: 1rem 0; padding: 1rem; background: #fff3cd; border: 1px solid #ffc107; }
        .warning-title { font-weight: bold; margin-bottom: 0.5rem; }
        .warning ul { margin: 0; padding-left: 1.5rem; }
        .inline-form { display: inline-block; margin: 0; }
        .link-button { border: none; background: none; color: #0457c8; cursor: pointer; text-decoration: underline; padding: 0; }
        .low-stock { background: #fff3cd; }
    </style>
</head>
<body>
<h2>Warehouse Inventory</h2>
<p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>

<% if (message != null && !message.isBlank()) { %>
<div class="message"><%= esc(message) %></div>
<% } %>
<% if (error != null && !error.isBlank()) { %>
<div class="error"><%= esc(error) %></div>
<% } %>

<% if (!lowStockWarnings.isEmpty()) { %>
<div class="warning">
    <div class="warning-title">Low Stock Warning (below 10 units)</div>
    <ul>
        <% for (String warning : lowStockWarnings) { %>
        <li><%= esc(warning) %></li>
        <% } %>
    </ul>
</div>
<% } %>

<form method="post" action="<%= request.getContextPath() %>/warehouse">
    <input type="hidden" name="action" value="save">
    <% if (isEdit) { %>
    <input type="hidden" name="id" value="<%= editing.getId() %>">
    <% } %>

    <div class="grid">
        <label for="product">Product</label>
        <input id="product" name="product" type="text" required
               value="<%= editing == null ? "" : esc(editing.getProduct()) %>">

        <label for="quantity">Quantity</label>
        <input id="quantity" name="quantity" type="number" required
               value="<%= editing == null ? "" : editing.getQuantity() %>">
    </div>

    <div class="actions">
        <button type="submit"><%= isEdit ? "Update" : "Create" %></button>
        <a href="<%= request.getContextPath() %>/warehouse">Clear</a>
    </div>
</form>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Product</th>
        <th>Quantity</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <% for (WarehouseEntity item : items) { %>
    <tr class="<%= item.getQuantity() < 10 ? "low-stock" : "" %>">
        <td><%= item.getId() %></td>
        <td><%= esc(item.getProduct()) %></td>
        <td><%= item.getQuantity() %><%= item.getQuantity() < 10 ? " !" : "" %></td>
        <td>
            <a href="<%= request.getContextPath() %>/warehouse?editId=<%= item.getId() %>">Edit</a>
            <form class="inline-form" method="post" action="<%= request.getContextPath() %>/warehouse">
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
