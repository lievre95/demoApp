<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.demoapp.entity.InboundDeliveryRequestEntity" %>
<%!
    private String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    List<InboundDeliveryRequestEntity> items = (List<InboundDeliveryRequestEntity>) request.getAttribute("items");
    if (items == null) items = Collections.emptyList();
    InboundDeliveryRequestEntity editing = (InboundDeliveryRequestEntity) request.getAttribute("editing");
    Long editId = (Long) request.getAttribute("editId");
    String message = (String) request.getAttribute("message");
    String error = (String) request.getAttribute("error");
    boolean isEdit = editing != null && editing.getId() != null;
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Inbound Delivery Requests</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 2rem; }
        .grid { display: grid; grid-template-columns: 130px 1fr; gap: 0.6rem 1rem; max-width: 540px; }
        .actions { margin-top: 1rem; display: flex; gap: 0.5rem; }
        table { border-collapse: collapse; margin-top: 2rem; width: 100%; max-width: 1100px; }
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
<h2>Inbound Delivery Requests</h2>
<p><a href="<%= request.getContextPath() %>/">Back to Home</a></p>

<% if (message != null && !message.isBlank()) { %>
<div class="message"><%= esc(message) %></div>
<% } %>
<% if (error != null && !error.isBlank()) { %>
<div class="error"><%= esc(error) %></div>
<% } %>

<form method="post" action="<%= request.getContextPath() %>/deliveries">
    <input type="hidden" name="action" value="save">
    <% if (isEdit) { %>
    <input type="hidden" name="id" value="<%= editing.getId() %>">
    <% } %>

    <div class="grid">
        <label for="carrier">Carrier</label>
        <input id="carrier" name="carrier" type="text" required
               value="<%= editing == null ? "" : esc(editing.getCarrier()) %>">

        <label for="companyName">Company Name</label>
        <input id="companyName" name="companyName" type="text" required
               value="<%= editing == null ? "" : esc(editing.getCompanyName()) %>">

        <label for="goods">Goods</label>
        <div>
            <input id="goods" name="goods" type="text"
                   value="<%= editing == null ? "" : esc(editing.getGoods()) %>">
            <div class="hint">Comma-separated list (e.g., item1,item2,item3)</div>
        </div>

        <label for="deliveryDate">Delivery Date</label>
        <input id="deliveryDate" name="deliveryDate" type="date"
               value="<%= editing == null || editing.getDeliveryDate() == null ? "" : editing.getDeliveryDate() %>">

        <label for="price">Price</label>
        <input id="price" name="price" type="number" step="0.01" required
               value="<%= editing == null ? "" : editing.getPrice() %>">
    </div>

    <div class="actions">
        <button type="submit"><%= isEdit ? "Update" : "Create" %></button>
        <a href="<%= request.getContextPath() %>/deliveries">Clear</a>
    </div>
</form>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Carrier</th>
        <th>Company</th>
        <th>Goods</th>
        <th>Delivery Date</th>
        <th>Price</th>
        <th>Actions</th>
    </tr>
    </thead>
    <tbody>
    <% for (InboundDeliveryRequestEntity item : items) { %>
    <tr>
        <td><%= item.getId() %></td>
        <td><%= esc(item.getCarrier()) %></td>
        <td><%= esc(item.getCompanyName()) %></td>
        <td><%= esc(item.getGoods()) %></td>
        <td><%= item.getDeliveryDate() != null ? item.getDeliveryDate() : "" %></td>
        <td><%= String.format("%.2f", item.getPrice()) %></td>
        <td>
            <a href="<%= request.getContextPath() %>/deliveries?editId=<%= item.getId() %>">Edit</a>
            <form class="inline-form" method="post" action="<%= request.getContextPath() %>/deliveries">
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
