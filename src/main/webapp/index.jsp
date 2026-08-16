<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Demo App</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 2rem;
            color: #333;
        }

        h1 {
            font-weight: normal;
            margin-bottom: 0.5rem;
        }

        .subtitle {
            color: #666;
            margin-bottom: 2rem;
        }

        ul {
            list-style: none;
            padding: 0;
            max-width: 500px;
        }

        li {
            border-bottom: 1px solid #ddd;
        }

        li:first-child {
            border-top: 1px solid #ddd;
        }

        a {
            display: block;
            padding: 1rem;
            text-decoration: none;
            color: #333;
        }

        a:hover {
            background: #f5f5f5;
        }

        .label {
            font-weight: bold;
        }

        .desc {
            color: #666;
            font-size: 0.9rem;
            margin-top: 0.25rem;
        }
    </style>
</head>
<body>

<h1>Demo App</h1>
<p class="subtitle">Control Panel</p>

<ul>
    <li>
        <a href="<%= request.getContextPath() %>/persons">
            <div class="label">Persons</div>
            <div class="desc">Manage people records</div>
        </a>
    </li>
    <li>
        <a href="<%= request.getContextPath() %>/trucks">
            <div class="label">Trucks</div>
            <div class="desc">Track fleet and insurance</div>
        </a>
    </li>
    <li>
        <a href="<%= request.getContextPath() %>/warehouse">
            <div class="label">Warehouse</div>
            <div class="desc">Inventory management</div>
        </a>
    </li>
    <li>
        <a href="<%= request.getContextPath() %>/objects">
            <div class="label">Storage Objects</div>
            <div class="desc">Physical objects and dimensions</div>
        </a>
    </li>
    <li>
        <a href="<%= request.getContextPath() %>/deliveries">
            <div class="label">Delivery Requests</div>
            <div class="desc">Inbound deliveries and pricing</div>
        </a>
    </li>
</ul>

</body>
</html>