<%-- 
    Document   : disponibilidad
    Created on : 24/11/2026, 1:03:15 a. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.esquinapp.modelo.Producto"%>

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
    List<Producto> productos =
        (List<Producto>) request.getAttribute("productos");

    String error = (String) request.getAttribute("error");
    String mensaje = request.getParameter("mensaje");

    String ruta = request.getContextPath();
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">
    <title>Disponibilidad de productos</title>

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

        .disponible {
            color: green;
            font-weight: bold;
        }

        .no-disponible {
            color: #c62828;
            font-weight: bold;
        }

        button, .boton {
            color: white;
            padding: 10px 15px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
        }

        .habilitar {
            background: #2e7d32;
        }

        .deshabilitar {
            background: #c62828;
        }

        .gris {
            background: #607d8b;
        }

        .correcto {
            background: #d4edda;
            color: #155724;
            padding: 12px;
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

    <h2>Disponibilidad de productos</h2>

    <% if (error != null) { %>

        <p class="error"><%= escapar(error) %></p>

    <% } else if ("actualizado".equals(mensaje)) { %>

        <p class="correcto">
            Disponibilidad actualizada correctamente.
        </p>

    <% } %>

    <table>

        <thead>
            <tr>
                <th>ID</th>
                <th>Producto</th>
                <th>Precio</th>
                <th>Estado</th>
                <th>Acción</th>
            </tr>
        </thead>

        <tbody>

        <% if (productos != null && !productos.isEmpty()) {

            for (Producto p : productos) { %>

            <tr>

                <td><%= p.getIdProducto() %></td>

                <td><%= escapar(p.getNombre()) %></td>

                <td>$ <%= p.getPrecio() %></td>

                <td class="<%= p.isDisponible()
                              ? "disponible"
                              : "no-disponible" %>">

                    <%= p.isDisponible()
                        ? "Disponible" : "No disponible" %>

                </td>

                <td>

                    <form action="<%= ruta %>/disponibilidad"
                          method="post">

                        <input type="hidden"
                               name="idProducto"
                               value="<%= p.getIdProducto() %>">

                        <input type="hidden"
                               name="disponible"
                               value="<%= !p.isDisponible() %>">

                        <button type="submit"
                                class="<%= p.isDisponible()
                                          ? "deshabilitar"
                                          : "habilitar" %>">

                            <%= p.isDisponible()
                                ? "Deshabilitar"
                                : "Habilitar" %>

                        </button>

                    </form>

                </td>

            </tr>

        <%  }

           } else { %>

            <tr>
                <td colspan="5">
                    No hay productos registrados.
                </td>
            </tr>

        <% } %>

        </tbody>

    </table>

    <br>

    <a class="boton gris" href="<%= ruta %>/index.jsp">
        Menú principal
    </a>

</div>

</body>
</html>