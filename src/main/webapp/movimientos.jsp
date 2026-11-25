<%-- 
    Document   : movimientos
    Created on : 24/11/2026, 1:02:51 a. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.esquinapp.modelo.Insumo"%>
<%@page import="com.esquinapp.modelo.MovimientoInventario"%>
<%@page import="java.time.format.DateTimeFormatter"%>

<%!
    private String escapar(String texto) {
        if (texto == null) return "";
        return texto.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    List<MovimientoInventario> movimientos =
        (List<MovimientoInventario>)
        request.getAttribute("movimientos");

    List<Insumo> insumos =
        (List<Insumo>) request.getAttribute("insumos");

    String error = (String) request.getAttribute("error");

    String ruta = request.getContextPath();

    DateTimeFormatter formato =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">
    <title>Movimientos de inventario</title>

    <style>

        body {
            font-family: Arial, sans-serif;
            background: #f1f2f5;
            margin: 0;
        }

        header {
            background: #263238;
            color: white;
            padding: 18px;
            text-align: center;
        }

        .contenedor {
            width: 85%;
            max-width: 1000px;
            margin: 25px auto;
            background: white;
            padding: 25px;
            border-radius: 6px;
            box-sizing: border-box;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 12px;
            text-align: center;
        }

        th {
            background: #e3eaf0;
        }

        .entrada {
            color: green;
            font-weight: bold;
        }

        .salida {
            color: #c62828;
            font-weight: bold;
        }

        .boton {
            background: #1976d2;
            color: white;
            padding: 10px 15px;
            text-decoration: none;
            border-radius: 4px;
            display: inline-block;
            margin: 5px;
        }

        .gris {
            background: #607d8b;
        }

        .error {
            background: #f8d7da;
            color: #721c24;
            padding: 12px;
        }

    </style>

</head>

<body>

<header>
    <h2>LA ESQUINAPP</h2>
    Restaurante La Terraza
</header>

<div class="contenedor">

    <h2>Historial de movimientos</h2>

    <% if (error != null) { %>

        <p class="error"><%= escapar(error) %></p>

    <% } %>

    <table>

        <thead>
            <tr>
                <th>ID movimiento</th>
                <th>Insumo</th>
                <th>Tipo</th>
                <th>Cantidad</th>
                <th>Unidad</th>
                <th>Fecha</th>
            </tr>
        </thead>

        <tbody>

        <% if (movimientos != null && !movimientos.isEmpty()) {

            for (MovimientoInventario m : movimientos) {

                String nombre = "Insumo " + m.getIdInsumo();
                String unidad = "";

                if (insumos != null) {

                    for (Insumo i : insumos) {

                        if (i.getIdInsumo() == m.getIdInsumo()) {

                            nombre = i.getNombre();
                            unidad = i.getUnidad();

                            break;
                        }
                    }
                }
        %>

            <tr>

                <td><%= m.getIdMovimiento() %></td>

                <td><%= escapar(nombre) %></td>

                <td class="<%= "ENTRADA".equals(m.getTipo())
                              ? "entrada" : "salida" %>">

                    <%= escapar(m.getTipo()) %>

                </td>

                <td><%= m.getCantidad() %></td>

                <td><%= escapar(unidad) %></td>

                <td>
                    <%= m.getFecha() != null
                        ? m.getFecha().format(formato) : "" %>
                </td>

            </tr>

        <%  }

           } else { %>

            <tr>
                <td colspan="6">
                    No hay movimientos registrados.
                </td>
            </tr>

        <% } %>

        </tbody>

    </table>

    <br>

    <a class="boton" href="<%= ruta %>/inventario">
        Volver al inventario
    </a>

    <a class="boton gris" href="<%= ruta %>/index.jsp">
        Menú principal
    </a>

</div>

</body>
</html>