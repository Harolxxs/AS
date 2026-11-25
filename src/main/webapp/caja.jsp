<%-- 
    Document   : caja
    Created on : 25/11/2026, 12:16:21 p. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.math.BigDecimal"%>
<%@page import="com.esquinapp.modelo.Gasto"%>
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
    String ruta = request.getContextPath();
    String mensaje = request.getParameter("mensaje");
    String error = (String) request.getAttribute("error");

    Object fecha = request.getAttribute("fecha");

    BigDecimal ingresos =
        (BigDecimal) request.getAttribute("ingresos");

    BigDecimal totalGastos =
        (BigDecimal) request.getAttribute("totalGastos");

    BigDecimal balance =
        (BigDecimal) request.getAttribute("balance");

    List<Gasto> gastos =
        (List<Gasto>) request.getAttribute("gastos");

    List<Object[]> resumenVentas =
        (List<Object[]>) request.getAttribute("resumenVentas");

    boolean cerrada = Boolean.TRUE.equals(
        request.getAttribute("cerrada"));

    boolean datosCargados = fecha != null
        && ingresos != null
        && totalGastos != null
        && balance != null
        && gastos != null
        && resumenVentas != null
        && request.getAttribute("cerrada") != null;

    DateTimeFormatter formato =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
%>

<!DOCTYPE html>
<html lang="es">
<head>

    <meta charset="UTF-8">
    <title>Caja y control diario</title>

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
            width: 90%;
            max-width: 1100px;
            margin: 25px auto;
            background: white;
            padding: 25px;
            border-radius: 8px;
            box-sizing: border-box;
        }

        .resumen {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 15px;
            margin-bottom: 25px;
        }

        .tarjeta {
            background: #f2f4f7;
            border: 1px solid #ddd;
            border-radius: 6px;
            padding: 15px;
            text-align: center;
        }

        .ingresos {
            color: #2e7d32;
        }

        .gastos {
            color: #c62828;
        }

        .balance {
            color: #1976d2;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 20px;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 10px;
            text-align: center;
        }

        th {
            background: #e3eaf0;
        }

        input {
            padding: 10px;
            margin: 5px;
            border: 1px solid #ccc;
            border-radius: 4px;
        }

        button, .boton {
            background: #1976d2;
            color: white;
            padding: 10px 15px;
            border: none;
            border-radius: 4px;
            text-decoration: none;
            display: inline-block;
            cursor: pointer;
            margin: 4px;
        }

        .gris {
            background: #607d8b;
        }

        .rojo {
            background: #c62828;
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

        .aviso {
            background: #fff3cd;
            color: #856404;
            padding: 12px;
        }

        @media (max-width: 700px) {
            .resumen {
                grid-template-columns: 1fr;
            }
        }

    </style>

</head>

<body>

<header>
    <h2>LA ESQUINAPP</h2>
    Restaurante La Terraza
</header>

<div class="contenedor">

    <h2>Caja y control diario</h2>

    <p>
        <strong>Fecha:</strong>
        <%= fecha != null ? fecha : "No disponible" %>
    </p>

    <% if (error != null) { %>

        <p class="error"><%= escapar(error) %></p>

    <% } else if ("gasto".equals(mensaje)) { %>

        <p class="correcto">
            Gasto registrado correctamente.
        </p>

    <% } else if ("cierre".equals(mensaje)) { %>

        <p class="correcto">
            Cierre diario realizado correctamente.
        </p>

    <% } %>

    <% if (!datosCargados) { %>

        <p class="aviso">
            No se pudo cargar toda la información de caja.
            Actualice la consulta.
        </p>

    <% } else { %>

        <% if (cerrada) { %>

            <p class="aviso">
                La jornada se encuentra cerrada.
                No se permiten nuevos pagos ni gastos.
            </p>

        <% } %>

        <div class="resumen">

            <div class="tarjeta">
                <h3>Ingresos del día</h3>
                <h2 class="ingresos">
                    $ <%= ingresos %>
                </h2>
            </div>

            <div class="tarjeta">
                <h3>Gastos del día</h3>
                <h2 class="gastos">
                    $ <%= totalGastos %>
                </h2>
            </div>

            <div class="tarjeta">
                <h3>Balance diario</h3>
                <h2 class="balance">
                    $ <%= balance %>
                </h2>
            </div>

        </div>

        <a class="boton" href="<%= ruta %>/caja">
            Actualizar información
        </a>

        <hr>

        <h3>Registrar gasto</h3>

        <% if (!cerrada) { %>

            <form action="<%= ruta %>/caja" method="post">

                <input type="hidden"
                       name="accion" value="gasto">

                <label>Concepto:</label>

                <input type="text"
                       name="concepto"
                       maxlength="100"
                       required>

                <label>Valor:</label>

                <input type="number"
                       name="valor"
                       min="0.01"
                       max="99999999.99"
                       step="0.01"
                       required>

                <button type="submit">
                    Registrar gasto
                </button>

            </form>

        <% } else { %>

            <p>No se pueden registrar gastos después del cierre.</p>

        <% } %>

        <h3>Gastos registrados del día</h3>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Concepto</th>
                    <th>Valor</th>
                    <th>Fecha</th>
                </tr>
            </thead>

            <tbody>

            <% if (!gastos.isEmpty()) {

                for (Gasto g : gastos) { %>

                <tr>
                    <td><%= g.getIdGasto() %></td>

                    <td><%= escapar(g.getConcepto()) %></td>

                    <td>$ <%= g.getValor() %></td>

                    <td>
                        <%= g.getFecha() != null
                            ? g.getFecha().format(formato)
                            : "" %>
                    </td>
                </tr>

            <%  }

               } else { %>

                <tr>
                    <td colspan="4">
                        No hay gastos registrados.
                    </td>
                </tr>

            <% } %>

            </tbody>

        </table>

        <hr>

        <h3>Resumen de ventas</h3>

        <% if (!resumenVentas.isEmpty()) {

            Object[] totales = resumenVentas.get(0);
        %>

            <p>
                <strong>Pedidos pagados:</strong>
                <%= totales[3] %>

                &nbsp;&nbsp;

                <strong>Unidades vendidas:</strong>
                <%= totales[1] %>

                &nbsp;&nbsp;

                <strong>Valor de ventas:</strong>
                $ <%= totales[2] %>
            </p>

            <table>

                <thead>
                    <tr>
                        <th>Producto</th>
                        <th>Unidades vendidas</th>
                        <th>Valor total</th>
                    </tr>
                </thead>

                <tbody>

                <% for (int i = 1;
                        i < resumenVentas.size(); i++) {

                    Object[] fila = resumenVentas.get(i);
                %>

                    <tr>
                        <td>
                            <%= escapar(String.valueOf(fila[0])) %>
                        </td>

                        <td><%= fila[1] %></td>

                        <td>$ <%= fila[2] %></td>
                    </tr>

                <% } %>

                <% if (resumenVentas.size() == 1) { %>

                    <tr>
                        <td colspan="3">
                            No hay ventas registradas hoy.
                        </td>
                    </tr>

                <% } %>

                </tbody>

            </table>

        <% } %>

        <hr>

        <h3>Cierre diario</h3>

        <% if (!cerrada) { %>

            <form action="<%= ruta %>/caja"
                  method="post"
                  onsubmit="return confirm(
                    '¿Desea realizar el cierre diario? '
                    + 'No podrá registrar más pagos ni gastos hoy.'
                  );">

                <input type="hidden"
                       name="accion" value="cerrar">

                <button class="rojo" type="submit">
                    Realizar cierre diario
                </button>

            </form>

        <% } else { %>

            <p>El cierre diario ya fue realizado.</p>

        <% } %>

    <% } %>

    <br>

    <a class="boton"
       href="<%= ruta %>/caja?accion=cierres">
        Historial de cierres
    </a>

    <a class="boton gris"
       href="<%= ruta %>/index.jsp">
        Menú principal
    </a>

</div>

</body>
</html>