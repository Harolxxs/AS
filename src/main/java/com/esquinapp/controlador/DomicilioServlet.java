/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.controlador;

import com.esquinapp.dao.DomicilioDAO;
import com.esquinapp.modelo.Domicilio;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet(name = "DomicilioServlet", urlPatterns = {"/DomicilioServlet", "/domicilios"})
public class DomicilioServlet extends HttpServlet {

    private final DomicilioDAO domicilioDAO = new DomicilioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        String mensaje = request.getParameter("mensaje");
        String error = request.getParameter("error");

        try {
            request.setAttribute("pedidosDisponibles", domicilioDAO.listarPedidosDisponibles());
            request.setAttribute("domiciliarios", domicilioDAO.listarDomiciliariosActivos());

            if ("entregados".equals(accion)) {
                request.setAttribute("vista", "entregados");
                request.setAttribute("domicilios", domicilioDAO.listarEntregados());
            } else if ("filtrar".equals(accion)) {
                String idDomStr = request.getParameter("idDomiciliario");
                if (idDomStr != null && !idDomStr.isBlank()) {
                    int idDomiciliario = Integer.parseInt(idDomStr);
                    request.setAttribute("vista", "filtrados");
                    request.setAttribute("idDomiciliarioFiltro", idDomiciliario);
                    request.setAttribute("domicilios", domicilioDAO.listarPorDomiciliario(idDomiciliario));
                } else {
                    request.setAttribute("vista", "activos");
                    request.setAttribute("domicilios", domicilioDAO.listarActivos());
                }
            } else {
                request.setAttribute("vista", "activos");
                request.setAttribute("domicilios", domicilioDAO.listarActivos());
            }

            if ("detalle".equals(accion)) {
                String idStr = request.getParameter("idDomicilio");
                if (idStr != null && !idStr.isBlank()) {
                    Domicilio det = domicilioDAO.buscarPorId(Integer.parseInt(idStr));
                    if (det != null) {
                        request.setAttribute("detalleDomicilio", det);
                    } else {
                        error = "No se encontró el domicilio solicitado.";
                    }
                }
            }
        } catch (SQLException | NumberFormatException e) {
            error = "Error al consultar domicilios: " + e.getMessage();
        }

        if (mensaje != null && !mensaje.isBlank()) {
            request.setAttribute("mensaje", mensaje);
        }
        if (error != null && !error.isBlank()) {
            request.setAttribute("error", error);
        }

        request.getRequestDispatcher("domicilios.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");
        String ctx = request.getContextPath();

        try {
            if ("registrar".equals(accion)) {
                String idPedidoStr = request.getParameter("idPedido");
                String cliente = request.getParameter("cliente");
                String telefono = request.getParameter("telefono");
                String direccion = request.getParameter("direccion");
                String referencia = request.getParameter("referencia");
                String formaPago = request.getParameter("formaPago");

                if (idPedidoStr == null || idPedidoStr.isBlank()
                        || cliente == null || cliente.isBlank()
                        || telefono == null || telefono.isBlank()
                        || direccion == null || direccion.isBlank()
                        || formaPago == null || formaPago.isBlank()) {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=Todos+los+campos+obligatorios+deben+diligenciarse.");
                    return;
                }

                int idPedido = Integer.parseInt(idPedidoStr);
                if (!domicilioDAO.existePedido(idPedido)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=El+pedido+seleccionado+no+existe.");
                    return;
                }
                if (domicilioDAO.existeDomicilioPorPedido(idPedido)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=El+pedido+ya+tiene+un+domicilio+registrado.");
                    return;
                }

                Domicilio d = new Domicilio();
                d.setIdPedido(idPedido);
                d.setCliente(cliente.trim());
                d.setTelefono(telefono.trim());
                d.setDireccion(direccion.trim());
                d.setReferencia(referencia != null ? referencia.trim() : "");
                d.setFormaPago(formaPago.trim());

                if (domicilioDAO.registrarDomicilio(d)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?mensaje=Domicilio+registrado+correctamente.");
                } else {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=No+se+pudo+registrar+el+domicilio.");
                }

            } else if ("asignar".equals(accion)) {
                int idDomicilio = Integer.parseInt(request.getParameter("idDomicilio"));
                String idDomiciliarioStr = request.getParameter("idDomiciliario");
                if (idDomiciliarioStr == null || idDomiciliarioStr.isBlank()) {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=Debe+seleccionar+un+domiciliario+activo.");
                    return;
                }
                int idDomiciliario = Integer.parseInt(idDomiciliarioStr);
                if (domicilioDAO.asignarDomiciliario(idDomicilio, idDomiciliario)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?mensaje=Domiciliario+asignado+correctamente.");
                } else {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=No+fue+posible+asignar+el+domiciliario.");
                }

            } else if ("despachar".equals(accion)) {
                int idDomicilio = Integer.parseInt(request.getParameter("idDomicilio"));
                if (domicilioDAO.despacharDomicilio(idDomicilio)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?mensaje=Domicilio+despachado+correctamente.");
                } else {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=No+se+puede+despachar.+Verifique+que+tenga+domiciliario+asignado.");
                }

            } else if ("entregar".equals(accion)) {
                int idDomicilio = Integer.parseInt(request.getParameter("idDomicilio"));
                if (domicilioDAO.entregarDomicilio(idDomicilio)) {
                    response.sendRedirect(ctx + "/DomicilioServlet?mensaje=Domicilio+marcado+como+Entregado.");
                } else {
                    response.sendRedirect(ctx + "/DomicilioServlet?error=Solo+se+pueden+entregar+domicilios+en+estado+Despachado.");
                }
            } else {
                response.sendRedirect(ctx + "/DomicilioServlet");
            }
        } catch (SQLException | NumberFormatException e) {
            response.sendRedirect(ctx + "/DomicilioServlet?error=Error+en+la+operacion:+" + e.getMessage());
        }
    }
}