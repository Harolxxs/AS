/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.controlador;

import com.esquinapp.dao.UsuarioDAO;
import com.esquinapp.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/UsuarioServlet", "/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        String mensaje = request.getParameter("mensaje");
        String error = request.getParameter("error");

        if ("logout".equals(accion)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login.jsp?mensaje=Sesion+cerrada+correctamente.");
            return;
        }

        try {
            if ("filtrar".equals(accion)) {
                String rol = request.getParameter("rol");
                if (rol != null && !rol.isBlank()) {
                    request.setAttribute("rolFiltro", rol);
                    request.setAttribute("usuarios", usuarioDAO.listarPorRol(rol));
                } else {
                    request.setAttribute("usuarios", usuarioDAO.listarUsuarios());
                }
            } else {
                request.setAttribute("usuarios", usuarioDAO.listarUsuarios());
            }

            if ("editar".equals(accion)) {
                String idStr = request.getParameter("idUsuario");
                if (idStr != null && !idStr.isBlank()) {
                    Usuario uEdit = usuarioDAO.buscarPorId(Integer.parseInt(idStr));
                    if (uEdit != null) {
                        request.setAttribute("usuarioEditar", uEdit);
                    } else {
                        error = "No se encontró el usuario seleccionado.";
                    }
                }
            }
        } catch (SQLException | NumberFormatException e) {
            error = "Error al consultar usuarios: " + e.getMessage();
        }

        if (mensaje != null && !mensaje.isBlank()) {
            request.setAttribute("mensaje", mensaje);
        }
        if (error != null && !error.isBlank()) {
            request.setAttribute("error", error);
        }

        request.getRequestDispatcher("usuarios.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        String ctx = request.getContextPath();

        try {
            if ("login".equals(accion)) {
                String usuario = request.getParameter("usuario");
                String contrasena = request.getParameter("contrasena");

                if (usuario == null || usuario.isBlank() || contrasena == null || contrasena.isBlank()) {
                    response.sendRedirect(ctx + "/login.jsp?error=Debe+ingresar+usuario+y+contrasena.");
                    return;
                }

                Usuario u = usuarioDAO.autenticar(usuario.trim(), contrasena.trim());
                if (u == null) {
                    response.sendRedirect(ctx + "/login.jsp?error=Usuario+o+contrasena+incorrectos.");
                    return;
                }
                if (!"Activo".equalsIgnoreCase(u.getEstado())) {
                    response.sendRedirect(ctx + "/login.jsp?error=La+cuenta+se+encuentra+Inactiva.+Contacte+a+la+Propietaria.");
                    return;
                }

                HttpSession session = request.getSession(true);
                session.setAttribute("usuarioActivo", u);
                response.sendRedirect(ctx + "/index.jsp");

            } else if ("registrar".equals(accion)) {
                String nombre = request.getParameter("nombre");
                String documento = request.getParameter("documento");
                String usuario = request.getParameter("usuario");
                String contrasena = request.getParameter("contrasena");
                String rol = request.getParameter("rol");

                if (nombre == null || nombre.isBlank()
                        || documento == null || documento.isBlank()
                        || usuario == null || usuario.isBlank()
                        || contrasena == null || contrasena.isBlank()
                        || rol == null || rol.isBlank()) {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=Todos+los+campos+obligatorios+deben+diligenciarse.");
                    return;
                }

                if (usuarioDAO.existeUsuarioODocumento(usuario.trim(), documento.trim())) {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=Ya+existe+un+usuario+con+ese+nombre+de+acceso+o+documento.");
                    return;
                }

                Usuario nuevo = new Usuario();
                nuevo.setNombre(nombre.trim());
                nuevo.setDocumento(documento.trim());
                nuevo.setUsuario(usuario.trim());
                nuevo.setContrasena(contrasena.trim());
                nuevo.setRol(rol.trim());

                if (usuarioDAO.registrarUsuario(nuevo)) {
                    response.sendRedirect(ctx + "/UsuarioServlet?mensaje=Usuario+registrado+correctamente.");
                } else {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=No+se+pudo+registrar+el+usuario.");
                }

            } else if ("actualizar".equals(accion)) {
                int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
                String nombre = request.getParameter("nombre");
                String documento = request.getParameter("documento");
                String usuario = request.getParameter("usuario");
                String contrasena = request.getParameter("contrasena");
                String rol = request.getParameter("rol");

                if (nombre == null || nombre.isBlank()
                        || documento == null || documento.isBlank()
                        || usuario == null || usuario.isBlank()
                        || contrasena == null || contrasena.isBlank()
                        || rol == null || rol.isBlank()) {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=Todos+los+campos+son+obligatorios+para+actualizar.");
                    return;
                }

                if (usuarioDAO.existeUsuarioODocumentoEditar(usuario.trim(), documento.trim(), idUsuario)) {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=El+usuario+o+documento+ya+pertenece+a+otro+trabajador.");
                    return;
                }

                Usuario editado = new Usuario();
                editado.setIdUsuario(idUsuario);
                editado.setNombre(nombre.trim());
                editado.setDocumento(documento.trim());
                editado.setUsuario(usuario.trim());
                editado.setContrasena(contrasena.trim());
                editado.setRol(rol.trim());

                if (usuarioDAO.actualizarUsuario(editado)) {
                    response.sendRedirect(ctx + "/UsuarioServlet?mensaje=Usuario+actualizado+correctamente.");
                } else {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=No+se+pudo+actualizar+el+usuario.");
                }

            } else if ("estado".equals(accion)) {
                int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
                String nuevoEstado = request.getParameter("nuevoEstado");
                if (!"Activo".equals(nuevoEstado) && !"Inactivo".equals(nuevoEstado)) {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=Estado+no+valido.");
                    return;
                }
                if (usuarioDAO.cambiarEstado(idUsuario, nuevoEstado)) {
                    response.sendRedirect(ctx + "/UsuarioServlet?mensaje=Estado+del+usuario+actualizado+a+" + nuevoEstado + ".");
                } else {
                    response.sendRedirect(ctx + "/UsuarioServlet?error=No+se+pudo+cambiar+el+estado+del+usuario.");
                }
            } else {
                response.sendRedirect(ctx + "/UsuarioServlet");
            }
        } catch (SQLException | NumberFormatException e) {
            response.sendRedirect(ctx + "/UsuarioServlet?error=Error+en+la+operacion:+" + e.getMessage());
        }
    }
}
