<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.esquinapp.modelo.CierreDiario"%>

<%
    List<CierreDiario> cierres =
        (List<CierreDiario>) request.getAttribute("cierres");

    String ruta = request.getContextPath();

    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html lang="es">
<head>

    <meta charset="UTF-8">
    <title>Historial de cierres diarios</title>

    <style>

        body {
            font-family: Arial, sans-serif;
            background: #f2f4f7;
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
            padding: 25px;
            background: white;
            border-radius: 8px;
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

        .boton {
            display: inline-block;
            background: #1976d2;
            color: white;
            text-decoration: none;
            padding: 10px 15px;
            border-radius: 4px;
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

    <h2>Historial de cierres diarios</h2>

    <% if (error != null) { %>

        <p class="error">
            No fue posible consultar el historial de cierres.
        </p>

    <% } %>

    <table>

        <thead>
            <tr>
                <th>ID cierre</th>
                <th>Fecha</th>
                <th>Ingresos</th>
                <th>Gastos</th>
                <th>Balance</th>
            </tr>
        </thead>

        <tbody>

        <% if (cierres != null && !cierres.isEmpty()) {

            for (CierreDiario c : cierres) { %>

                <tr>
                    <td><%= c.getIdCierre() %></td>

                    <td><%= c.getFecha() %></td>

                    <td>$ <%= c.getIngresos() %></td>

                    <td>$ <%= c.getGastos() %></td>

                    <td>$ <%= c.getBalance() %></td>
                </tr>

        <%  }

           } else { %>

            <tr>
                <td colspan="5">
                    <%= error != null
                        ? "Información no disponible."
                        : "No hay cierres diarios registrados." %>
                </td>
            </tr>

        <% } %>

        </tbody>

    </table>

    <br>

    <a class="boton" href="<%= ruta %>/caja">
        Volver a caja
    </a>

    <a class="boton gris" href="<%= ruta %>/index.jsp">
        Menú principal
    </a>

</div>

</body>
</html>