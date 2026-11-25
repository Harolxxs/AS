<%-- 
    Document   : inventario
    Created on : 24/11/2026, 1:02:21 a. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.esquinapp.modelo.Insumo"%>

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
    List<Insumo> insumos =
        (List<Insumo>) request.getAttribute("insumos");

    String error = (String) request.getAttribute("error");
    String mensaje = request.getParameter("mensaje");
    String ruta = request.getContextPath();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Gestión de inventario</title>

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
            width: 90%;
            max-width: 1100px;
            margin: 25px auto;
            background: white;
            padding: 25px;
            border-radius: 6px;
            box-sizing: border-box;
        }

        input, select {
            padding: 9px;
            margin: 5px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        button, .boton {
            background: #1976d2;
            color: white;
            padding: 9px 14px;
            border: none;
            border-radius: 4px;
            cursor: pointer;
            text-decoration: none;
            display: inline-block;
            margin: 3px;
        }

        .gris {
            background: #607d8b;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 10px;
            text-align: center;
        }

        th {
            background: #e3eaf0;
        }

        .agotado {
            color: #c62828;
            font-weight: bold;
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

        .tabla {
            overflow-x: auto;
        }
    </style>
</head>

<body>

<header>
    <h2>LA ESQUINAPP</h2>
    Restaurante La Terraza
</header>

<div class="contenedor">

    <h2>Gestión de inventario</h2>

    <% if (error != null) { %>

        <p class="error"><%= escapar(error) %></p>

    <% } else if ("registrado".equals(mensaje)) { %>

        <p class="correcto">
            Insumo registrado correctamente.
        </p>

    <% } else if ("movimiento".equals(mensaje)) { %>

        <p class="correcto">
            Movimiento registrado correctamente.
        </p>

    <% } %>

    <h3>Registrar producto o insumo</h3>

    <form action="<%= ruta %>/inventario" method="post">

        <input type="hidden" name="accion" value="registrar">

        <label>Nombre:</label>

        <input type="text" name="nombre"
               maxlength="80" required>

        <label>Unidad:</label>

        <select name="unidad" required>
            <option value="Kilogramos">Kilogramos</option>
            <option value="Litros">Litros</option>
            <option value="Unidades">Unidades</option>
            <option value="Gramos">Gramos</option>
        </select>

        <label>Existencia inicial:</label>

        <input type="number" name="existencia"
               min="0" max="999999999.999"
               step="0.001" value="0" required>

        <button type="submit">Registrar insumo</button>

    </form>

    <hr>

    <h3>Consulta de inventario</h3>

    <a class="boton" href="<%= ruta %>/inventario">
        Consultar existencias
    </a>

    <a class="boton" href="<%= ruta %>/inventario?accion=agotados">
        Consultar agotados
    </a>

    <a class="boton" href="<%= ruta %>/inventario?accion=movimientos">
        Ver movimientos
    </a>

    <div class="tabla">

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nombre</th>
                    <th>Unidad</th>
                    <th>Existencia</th>
                    <th>Estado</th>
                    <th>Registrar movimiento</th>
                </tr>
            </thead>

            <tbody>

            <% if (insumos != null && !insumos.isEmpty()) {

                for (Insumo i : insumos) { %>

                <tr>

                    <td><%= i.getIdInsumo() %></td>
                    <td><%= escapar(i.getNombre()) %></td>
                    <td><%= escapar(i.getUnidad()) %></td>
                    <td><%= i.getExistencia() %></td>

                    <td>

                        <% if (i.getExistencia().signum() == 0) { %>

                            <span class="agotado">Agotado</span>

                        <% } else { %>

                            Con existencias

                        <% } %>

                    </td>

                    <td>

                        <form action="<%= ruta %>/inventario"
                              method="post">

                            <input type="hidden"
                                   name="accion"
                                   value="movimiento">

                            <input type="hidden"
                                   name="idInsumo"
                                   value="<%= i.getIdInsumo() %>">

                            <select name="tipo">
                                <option value="ENTRADA">
                                    Entrada
                                </option>
                                <option value="SALIDA">
                                    Salida
                                </option>
                            </select>

                            <input type="number"
                                   name="cantidad"
                                   min="0.001"
                                   max="999999999.999"
                                   step="0.001"
                                   placeholder="Cantidad"
                                   style="width: 95px;"
                                   required>

                            <button type="submit">
                                Registrar
                            </button>

                        </form>

                    </td>

                </tr>

            <%  }

               } else { %>

                <tr>
                    <td colspan="6">
                        No hay insumos para mostrar.
                    </td>
                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

    <br>

    <a class="boton gris" href="<%= ruta %>/index.jsp">
        Menú principal
    </a>

</div>

</body>
</html>
