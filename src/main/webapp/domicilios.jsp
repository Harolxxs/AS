<%-- 
    Document   : domicilios
    Created on : 1/12/2026, 9:37:40 p. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="java.time.format.DateTimeFormatter"%>
<%@page import="com.esquinapp.modelo.Domicilio"%>
<%@page import="com.esquinapp.modelo.Pedido"%>
<%@page import="com.esquinapp.modelo.Usuario"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Domicilios - LA ESQUINAPP</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f2f4f7;
            margin: 0;
            padding: 0;
        }
        header {
            background-color: #263238;
            color: white;
            text-align: center;
            padding: 20px;
        }
        header h1 {
            margin: 0;
        }
        header p {
            margin: 5px 0 0;
        }
        .contenedor {
            max-width: 1100px;
            margin: 30px auto;
            background: white;
            padding: 25px;
            border-radius: 8px;
            border: 1px solid #ddd;
        }
        h2, h3 {
            color: #263238;
            margin-top: 0;
        }
        .alerta-ok {
            background-color: #e8f5e9;
            color: #2e7d32;
            padding: 12px;
            border-radius: 5px;
            margin-bottom: 15px;
            border: 1px solid #c8e6c9;
        }
        .alerta-error {
            background-color: #ffebee;
            color: #c62828;
            padding: 12px;
            border-radius: 5px;
            margin-bottom: 15px;
            border: 1px solid #ffcdd2;
        }
        .detalle-caja {
            background-color: #f8f9fa;
            border: 1px solid #cfd8dc;
            border-radius: 6px;
            padding: 15px;
            margin-bottom: 20px;
        }
        .grid-form {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 12px;
            margin-bottom: 15px;
        }
        .campo label {
            display: block;
            font-weight: bold;
            font-size: 13px;
            margin-bottom: 4px;
            color: #333;
        }
        .campo input, .campo select {
            width: 100%;
            padding: 8px;
            border: 1px solid #ccc;
            border-radius: 4px;
            box-sizing: border-box;
        }
        .boton {
            background-color: #1976d2;
            color: white;
            border: none;
            padding: 9px 16px;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            font-size: 13px;
            display: inline-block;
        }
        .boton:hover {
            background-color: #125aa0;
        }
        .boton-verde {
            background-color: #2e7d32;
        }
        .boton-naranja {
            background-color: #ef6c00;
        }
        .boton-gris {
            background-color: #546e7a;
        }
        .barra-filtros {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
            align-items: center;
            margin: 20px 0 15px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 10px;
            font-size: 13px;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 9px;
            text-align: left;
        }
        th {
            background-color: #eceff1;
            color: #263238;
        }
        .estado-pendiente {
            color: #ef6c00;
            font-weight: bold;
        }
        .estado-despachado {
            color: #1976d2;
            font-weight: bold;
        }
        .estado-entregado {
            color: #2e7d32;
            font-weight: bold;
        }
        .acciones-inline {
            display: flex;
            flex-wrap: wrap;
            gap: 5px;
            align-items: center;
        }
    </style>
</head>
<body>

<header>
    <h1>LA ESQUINAPP</h1>
    <p>Restaurante La Terraza</p>
</header>

<div class="contenedor">
    <h2>Gestión de Domicilios</h2>

    <%
        String mensaje = (String) request.getAttribute("mensaje");
        String error = (String) request.getAttribute("error");
        Domicilio detalle = (Domicilio) request.getAttribute("detalleDomicilio");
        List<Pedido> pedidosDisponibles = (List<Pedido>) request.getAttribute("pedidosDisponibles");
        List<Usuario> domiciliarios = (List<Usuario>) request.getAttribute("domiciliarios");
        List<Domicilio> domicilios = (List<Domicilio>) request.getAttribute("domicilios");
        String vista = (String) request.getAttribute("vista");
        Integer idDomFiltro = (Integer) request.getAttribute("idDomiciliarioFiltro");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    %>

    <% if (mensaje != null) { %>
        <div class="alerta-ok"><%= mensaje %></div>
    <% } %>

    <% if (error != null) { %>
        <div class="alerta-error"><%= error %></div>
    <% } %>

    <% if (detalle != null) { %>
        <div class="detalle-caja">
            <h3>Detalle del Domicilio #<%= detalle.getIdDomicilio() %> (Pedido #<%= detalle.getIdPedido() %>)</h3>
            <p>
                <strong>Cliente:</strong> <%= detalle.getCliente() %> |
                <strong>Teléfono:</strong> <%= detalle.getTelefono() %> |
                <strong>Forma de pago:</strong> <%= detalle.getFormaPago() %><br>
                <strong>Dirección:</strong> <%= detalle.getDireccion() %> |
                <strong>Referencia:</strong> <%= detalle.getReferencia() != null ? detalle.getReferencia() : "Sin referencia" %><br>
                <strong>Domiciliario:</strong> <%= detalle.getNombreDomiciliario() != null ? detalle.getNombreDomiciliario() : "Sin asignar" %> |
                <strong>Estado:</strong> <%= detalle.getEstado() %><br>
                <strong>Hora salida:</strong> <%= detalle.getHoraSalida() != null ? detalle.getHoraSalida().format(fmt) : "-" %> |
                <strong>Hora entrega:</strong> <%= detalle.getHoraEntrega() != null ? detalle.getHoraEntrega().format(fmt) : "-" %>
            </p>
            <a class="boton boton-gris" href="${pageContext.request.contextPath}/DomicilioServlet">Cerrar detalle</a>
        </div>
    <% } %>

    <h3>Registrar datos del domicilio</h3>
    <form action="${pageContext.request.contextPath}/DomicilioServlet" method="post">
        <input type="hidden" name="accion" value="registrar">
        <div class="grid-form">
            <div class="campo">
                <label>Pedido asociado *</label>
                <select name="idPedido" required>
                    <option value="">Seleccione un pedido</option>
                    <% if (pedidosDisponibles != null) {
                        for (Pedido p : pedidosDisponibles) { %>
                            <option value="<%= p.getIdPedido() %>">
                                Pedido #<%= p.getIdPedido() %> (<%= p.getEstado() %>)
                            </option>
                    <%  }
                    } %>
                </select>
            </div>
            <div class="campo">
                <label>Nombre del cliente *</label>
                <input type="text" name="cliente" maxlength="80" required>
            </div>
            <div class="campo">
                <label>Teléfono *</label>
                <input type="text" name="telefono" maxlength="20" required>
            </div>
            <div class="campo">
                <label>Dirección de entrega *</label>
                <input type="text" name="direccion" maxlength="150" required>
            </div>
            <div class="campo">
                <label>Referencia de ubicación</label>
                <input type="text" name="referencia" maxlength="150">
            </div>
            <div class="campo">
                <label>Forma de pago *</label>
                <select name="formaPago" required>
                    <option value="Efectivo">Efectivo</option>
                    <option value="Transferencia">Transferencia</option>
                    <option value="Datafono">Datáfono</option>
                </select>
            </div>
        </div>
        <button type="submit" class="boton">Registrar domicilio</button>
    </form>

    <hr style="margin: 25px 0; border: 0; border-top: 1px solid #ddd;">

    <div class="barra-filtros">
        <a class="boton" href="${pageContext.request.contextPath}/DomicilioServlet">Domicilios activos</a>
        <a class="boton boton-verde" href="${pageContext.request.contextPath}/DomicilioServlet?accion=entregados">Historial entregados</a>

        <form action="${pageContext.request.contextPath}/DomicilioServlet" method="get" style="display:flex; gap:6px; align-items:center;">
            <input type="hidden" name="accion" value="filtrar">
            <select name="idDomiciliario" style="padding:7px; border-radius:4px; border:1px solid #ccc;">
                <option value="">Filtrar por domiciliario...</option>
                <% if (domiciliarios != null) {
                    for (Usuario u : domiciliarios) { %>
                        <option value="<%= u.getIdUsuario() %>" <%= (idDomFiltro != null && idDomFiltro == u.getIdUsuario()) ? "selected" : "" %>>
                            <%= u.getNombre() %>
                        </option>
                <%  }
                } %>
            </select>
            <button type="submit" class="boton boton-gris">Filtrar</button>
        </form>
    </div>

    <h3>
        <% if ("entregados".equals(vista)) { %>
            Historial de domicilios entregados
        <% } else if ("filtrados".equals(vista)) { %>
            Domicilios asignados al domiciliario seleccionado
        <% } else { %>
            Domicilios activos (Pendientes y Despachados)
        <% } %>
    </h3>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Pedido</th>
                <th>Cliente</th>
                <th>Teléfono</th>
                <th>Dirección</th>
                <th>Pago</th>
                <th>Domiciliario</th>
                <th>Estado</th>
                <th>Salida / Entrega</th>
                <th>Acciones</th>
            </tr>
        </thead>
        <tbody>
            <% if (domicilios != null && !domicilios.isEmpty()) {
                for (Domicilio d : domicilios) {
                    String claseEstado = "estado-pendiente";
                    if ("Despachado".equals(d.getEstado())) claseEstado = "estado-despachado";
                    if ("Entregado".equals(d.getEstado())) claseEstado = "estado-entregado";
            %>
                <tr>
                    <td><%= d.getIdDomicilio() %></td>
                    <td>#<%= d.getIdPedido() %></td>
                    <td><%= d.getCliente() %></td>
                    <td><%= d.getTelefono() %></td>
                    <td><%= d.getDireccion() %></td>
                    <td><%= d.getFormaPago() %></td>
                    <td>
                        <% if ("Pendiente".equals(d.getEstado())) { %>
                            <form action="${pageContext.request.contextPath}/DomicilioServlet" method="post" class="acciones-inline">
                                <input type="hidden" name="accion" value="asignar">
                                <input type="hidden" name="idDomicilio" value="<%= d.getIdDomicilio() %>">
                                <select name="idDomiciliario" style="padding:4px;">
                                    <option value="">Sin asignar</option>
                                    <% if (domiciliarios != null) {
                                        for (Usuario u : domiciliarios) { %>
                                            <option value="<%= u.getIdUsuario() %>" <%= (d.getIdDomiciliario() != null && d.getIdDomiciliario() == u.getIdUsuario()) ? "selected" : "" %>>
                                                <%= u.getNombre() %>
                                            </option>
                                    <%  }
                                    } %>
                                </select>
                                <button type="submit" class="boton" style="padding:4px 8px; font-size:12px;">Asignar</button>
                            </form>
                        <% } else { %>
                            <%= d.getNombreDomiciliario() != null ? d.getNombreDomiciliario() : "Sin asignar" %>
                        <% } %>
                    </td>
                    <td class="<%= claseEstado %>"><%= d.getEstado() %></td>
                    <td>
                        S: <%= d.getHoraSalida() != null ? d.getHoraSalida().format(fmt) : "-" %><br>
                        E: <%= d.getHoraEntrega() != null ? d.getHoraEntrega().format(fmt) : "-" %>
                    </td>
                    <td>
                        <div class="acciones-inline">
                            <a class="boton boton-gris" style="padding:5px 8px; font-size:12px;"
                               href="${pageContext.request.contextPath}/DomicilioServlet?accion=detalle&idDomicilio=<%= d.getIdDomicilio() %>">
                                Ver
                            </a>

                            <% if ("Pendiente".equals(d.getEstado())) { %>
                                <form action="${pageContext.request.contextPath}/DomicilioServlet" method="post" style="margin:0;">
                                    <input type="hidden" name="accion" value="despachar">
                                    <input type="hidden" name="idDomicilio" value="<%= d.getIdDomicilio() %>">
                                    <button type="submit" class="boton boton-naranja" style="padding:5px 8px; font-size:12px;">
                                        Despachar
                                    </button>
                                </form>
                            <% } %>

                            <% if ("Despachado".equals(d.getEstado())) { %>
                                <form action="${pageContext.request.contextPath}/DomicilioServlet" method="post" style="margin:0;">
                                    <input type="hidden" name="accion" value="entregar">
                                    <input type="hidden" name="idDomicilio" value="<%= d.getIdDomicilio() %>">
                                    <button type="submit" class="boton boton-verde" style="padding:5px 8px; font-size:12px;">
                                        Entregar
                                    </button>
                                </form>
                            <% } %>
                        </div>
                    </td>
                </tr>
            <%  }
            } else { %>
                <tr>
                    <td colspan="10" style="text-align:center;">No hay domicilios registrados en esta vista.</td>
                </tr>
            <% } %>
        </tbody>
    </table>

    <div style="margin-top: 20px;">
        <a class="boton boton-gris" href="${pageContext.request.contextPath}/index.jsp">Menú principal</a>
    </div>
</div>

</body>
</html>