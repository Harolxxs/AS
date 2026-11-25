/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.controlador;

import com.esquinapp.dao.InventarioDAO;
import com.esquinapp.modelo.Insumo;
import com.esquinapp.modelo.MovimientoInventario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/inventario")
public class InventarioServlet extends HttpServlet {

    private final InventarioDAO inventarioDAO =
            new InventarioDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        try {

            if ("movimientos".equals(accion)) {

                request.setAttribute("movimientos",
                        inventarioDAO.listarMovimientos());

                request.setAttribute("insumos",
                        inventarioDAO.listarInsumos());

                request.getRequestDispatcher("/movimientos.jsp")
                        .forward(request, response);

            } else {

                if ("agotados".equals(accion)) {

                    request.setAttribute("insumos",
                            inventarioDAO.consultarAgotados());

                } else {

                    request.setAttribute("insumos",
                            inventarioDAO.listarInsumos());
                }

                request.getRequestDispatcher("/inventario.jsp")
                        .forward(request, response);
            }

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());

            if ("movimientos".equals(accion)) {

                request.getRequestDispatcher("/movimientos.jsp")
                        .forward(request, response);

            } else {

                request.getRequestDispatcher("/inventario.jsp")
                        .forward(request, response);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String accion = request.getParameter("accion");

        try {

            if ("registrar".equals(accion)) {

                String nombre = request.getParameter("nombre");
                String unidad = request.getParameter("unidad");

                BigDecimal existencia = new BigDecimal(
                        request.getParameter("existencia"));

                if (existencia.stripTrailingZeros().scale() > 3) {
                    throw new SQLException(
                            "Se permiten máximo tres decimales.");
                }

                Insumo insumo = new Insumo(
                        nombre, unidad, existencia);

                if (!inventarioDAO.registrarInsumo(insumo)) {
                    throw new SQLException(
                            "No se pudo registrar el insumo.");
                }

                response.sendRedirect(
                        request.getContextPath()
                        + "/inventario?mensaje=registrado");

                return;

            } else if ("movimiento".equals(accion)) {

                int idInsumo = Integer.parseInt(
                        request.getParameter("idInsumo"));

                String tipo = request.getParameter("tipo");

                BigDecimal cantidad = new BigDecimal(
                        request.getParameter("cantidad"));

                MovimientoInventario movimiento =
                        new MovimientoInventario(
                                idInsumo, tipo, cantidad);

                if (!inventarioDAO.registrarMovimiento(movimiento)) {
                    throw new SQLException(
                            "No se pudo registrar el movimiento.");
                }

                response.sendRedirect(
                        request.getContextPath()
                        + "/inventario?mensaje=movimiento");

                return;

            } else {

                throw new SQLException("Acción no válida.");
            }

        } catch (NumberFormatException e) {

            request.setAttribute("error",
                    "Ingresa una cantidad válida.");

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());
        }

        try {

            request.setAttribute("insumos",
                    inventarioDAO.listarInsumos());

        } catch (SQLException e) {

            request.setAttribute("error",
                    "No se pudo consultar el inventario.");
        }

        request.getRequestDispatcher("/inventario.jsp")
                .forward(request, response);
    }
}