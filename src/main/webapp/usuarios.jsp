<%-- 
    Document   : usuarios
    Created on : 2/12/2026, 12:07:05 a. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.esquinapp.modelo.Usuario"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Usuarios y Roles - LA ESQUINAPP</title>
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
            max-width: 1050px;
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
        .boton-rojo {
            background-color: #c62828;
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
        .estado-activo {
            color: #2e7d32;
            font-weight: bold;
        }
        .estado-inactivo {
            color: #c62828;
            font-weight: bold;
        }
        .acciones-inline {
            display: flex;
            gap: 6px;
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
    <h2>Gestión de Usuarios y Roles</h2>

    <%
        String mensaje = (String) request.getAttribute("mensaje");
        String error = (String) request.getAttribute("error");
        Usuario uEdit = (Usuario) request.getAttribute("usuarioEditar");
        List<Usuario> usuarios = (List<Usuario>) request.getAttribute("usuarios");
        String rolFiltro = (String) request.getAttribute("rolFiltro");
        boolean editando = (uEdit != null);
        String[] rolesDisponibles = {"Propietaria", "Mesero", "Cocinero", "Cajero", "Encargado", "Domiciliario"};
    %>

    <% if (mensaje != null) { %>
        <div class="alerta-ok"><%= mensaje %></div>
    <% } %>

    <% if (error != null) { %>
        <div class="alerta-error"><%= error %></div>
    <% } %>

    <h3><%= editando ? "Actualizar datos y rol del usuario #" + uEdit.getIdUsuario() : "Registrar nuevo usuario" %></h3>
    <form action="${pageContext.request.contextPath}/UsuarioServlet" method="post">
        <input type="hidden" name="accion" value="<%= editando ? "actualizar" : "registrar" %>">
        <% if (editando) { %>
            <input type="hidden" name="idUsuario" value="<%= uEdit.getIdUsuario() %>">
        <% } %>

        <div class="grid-form">
            <div class="campo">
                <label>Nombre completo *</label>
                <input type="text" name="nombre" maxlength="80" value="<%= editando ? uEdit.getNombre() : "" %>" required>
            </div>
            <div class="campo">
                <label>Documento *</label>
                <input type="text" name="documento" maxlength="20" value="<%= editando && uEdit.getDocumento() != null ? uEdit.getDocumento() : "" %>" required>
            </div>
            <div class="campo">
                <label>Usuario de acceso *</label>
                <input type="text" name="usuario" maxlength="30" value="<%= editando && uEdit.getUsuario() != null ? uEdit.getUsuario() : "" %>" required>
            </div>
            <div class="campo">
                <label>Contraseña *</label>
                <input type="password" name="contrasena" maxlength="100" value="<%= editando && uEdit.getContrasena() != null ? uEdit.getContrasena() : "" %>" required>
            </div>
            <div class="campo">
                <label>Rol operativo *</label>
                <select name="rol" required>
                    <% for (String r : rolesDisponibles) { %>
                        <option value="<%= r %>" <%= (editando && r.equals(uEdit.getRol())) ? "selected" : "" %>><%= r %></option>
                    <% } %>
                </select>
            </div>
        </div>

        <button type="submit" class="boton"><%= editando ? "Guardar cambios" : "Registrar usuario" %></button>
        <% if (editando) { %>
            <a class="boton boton-gris" href="${pageContext.request.contextPath}/UsuarioServlet">Cancelar edición</a>
        <% } %>
    </form>

    <hr style="margin: 25px 0; border: 0; border-top: 1px solid #ddd;">

    <div class="barra-filtros">
        <a class="boton" href="${pageContext.request.contextPath}/UsuarioServlet">Todos los usuarios</a>

        <form action="${pageContext.request.contextPath}/UsuarioServlet" method="get" style="display:flex; gap:6px; align-items:center;">
            <input type="hidden" name="accion" value="filtrar">
            <select name="rol" style="padding:7px; border-radius:4px; border:1px solid #ccc;">
                <option value="">Filtrar por rol...</option>
                <% for (String r : rolesDisponibles) { %>
                    <option value="<%= r %>" <%= (rolFiltro != null && rolFiltro.equals(r)) ? "selected" : "" %>><%= r %></option>
                <% } %>
            </select>
            <button type="submit" class="boton boton-gris">Filtrar</button>
        </form>
    </div>

    <h3>Personal registrado <%= (rolFiltro != null && !rolFiltro.isBlank()) ? "— Rol: " + rolFiltro : "" %></h3>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Documento</th>
                <th>Usuario</th>
                <th>Rol</th>
                <th>Estado</th>
                <th>Acciones</th>
            </tr>
        </thead>
        <tbody>
            <% if (usuarios != null && !usuarios.isEmpty()) {
                for (Usuario u : usuarios) {
                    boolean esActivo = "Activo".equalsIgnoreCase(u.getEstado());
            %>
                <tr>
                    <td><%= u.getIdUsuario() %></td>
                    <td><%= u.getNombre() %></td>
                    <td><%= u.getDocumento() != null ? u.getDocumento() : "-" %></td>
                    <td><%= u.getUsuario() != null ? u.getUsuario() : "-" %></td>
                    <td><%= u.getRol() %></td>
                    <td class="<%= esActivo ? "estado-activo" : "estado-inactivo" %>"><%= u.getEstado() %></td>
                    <td>
                        <div class="acciones-inline">
                            <a class="boton boton-gris" style="padding:5px 9px; font-size:12px;"
                               href="${pageContext.request.contextPath}/UsuarioServlet?accion=editar&idUsuario=<%= u.getIdUsuario() %>">
                                Editar
                            </a>

                            <form action="${pageContext.request.contextPath}/UsuarioServlet" method="post" style="margin:0;">
                                <input type="hidden" name="accion" value="estado">
                                <input type="hidden" name="idUsuario" value="<%= u.getIdUsuario() %>">
                                <input type="hidden" name="nuevoEstado" value="<%= esActivo ? "Inactivo" : "Activo" %>">
                                <button type="submit"
                                        class="boton <%= esActivo ? "boton-rojo" : "boton-verde" %>"
                                        style="padding:5px 9px; font-size:12px;">
                                    <%= esActivo ? "Inactivar" : "Activar" %>
                                </button>
                            </form>
                        </div>
                    </td>
                </tr>
            <%  }
            } else { %>
                <tr>
                    <td colspan="7" style="text-align:center;">No hay usuarios registrados para mostrar.</td>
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