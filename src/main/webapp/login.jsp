<%-- 
    Document   : login
    Created on : 2/12/2026, 12:06:24 a. m.
    Author     : harol
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión - LA ESQUINAPP</title>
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
            padding: 25px;
        }
        header h1 {
            margin: 0;
        }
        header p {
            margin-bottom: 0;
        }
        .caja-login {
            max-width: 400px;
            margin: 50px auto;
            background-color: white;
            border: 1px solid #ddd;
            border-radius: 8px;
            padding: 30px;
        }
        h2 {
            text-align: center;
            color: #263238;
            margin-top: 0;
        }
        .campo {
            margin-bottom: 15px;
        }
        .campo label {
            display: block;
            font-weight: bold;
            font-size: 13px;
            margin-bottom: 5px;
            color: #333;
        }
        .campo input {
            width: 100%;
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 5px;
            box-sizing: border-box;
        }
        .boton {
            width: 100%;
            background-color: #1976d2;
            color: white;
            border: none;
            padding: 11px;
            border-radius: 5px;
            font-size: 15px;
            cursor: pointer;
            margin-top: 5px;
        }
        .boton:hover {
            background-color: #125aa0;
        }
        .alerta-ok {
            background-color: #e8f5e9;
            color: #2e7d32;
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 15px;
            border: 1px solid #c8e6c9;
            font-size: 13px;
        }
        .alerta-error {
            background-color: #ffebee;
            color: #c62828;
            padding: 10px;
            border-radius: 5px;
            margin-bottom: 15px;
            border: 1px solid #ffcdd2;
            font-size: 13px;
        }
        .enlace-volver {
            display: block;
            text-align: center;
            margin-top: 16px;
            color: #546e7a;
            text-decoration: none;
            font-size: 13px;
        }
    </style>
</head>
<body>

<header>
    <h1>LA ESQUINAPP</h1>
    <p>Sistema de gestión - Restaurante La Terraza</p>
</header>

<div class="caja-login">
    <h2>Inicio de Sesión</h2>

    <%
        String mensaje = request.getParameter("mensaje");
        String error = request.getParameter("error");
    %>

    <% if (mensaje != null && !mensaje.isBlank()) { %>
        <div class="alerta-ok"><%= mensaje %></div>
    <% } %>

    <% if (error != null && !error.isBlank()) { %>
        <div class="alerta-error"><%= error %></div>
    <% } %>

    <form action="${pageContext.request.contextPath}/UsuarioServlet" method="post">
        <input type="hidden" name="accion" value="login">
        <div class="campo">
            <label>Usuario</label>
            <input type="text" name="usuario" maxlength="30" required>
        </div>
        <div class="campo">
            <label>Contraseña</label>
            <input type="password" name="contrasena" maxlength="100" required>
        </div>
        <button type="submit" class="boton">Ingresar</button>
    </form>

    <a class="enlace-volver" href="${pageContext.request.contextPath}/index.jsp">Ir al menú principal</a>
</div>

</body>
</html>
