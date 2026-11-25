/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.controlador;

import com.esquinapp.dao.CajaDAO;
import com.esquinapp.modelo.Gasto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;

@WebServlet("/caja")
public class CajaServlet extends HttpServlet {

    private final CajaDAO cajaDAO = new CajaDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        try {

            if ("cierres".equals(accion)) {

                request.setAttribute("cierres",
                        cajaDAO.listarCierres());

            } else {

                LocalDate fecha = cajaDAO.obtenerFechaActual();

                request.setAttribute("fecha", fecha);

                request.setAttribute("ingresos",
                        cajaDAO.consultarIngresos(fecha));

                request.setAttribute("gastos",
                        cajaDAO.consultarGastos(fecha));

                request.setAttribute("totalGastos",
                        cajaDAO.consultarTotalGastos(fecha));

                request.setAttribute("balance",
                        cajaDAO.consultarBalance(fecha));

                request.setAttribute("resumenVentas",
                        cajaDAO.consultarResumenVentas(fecha));

                request.setAttribute("cerrada",
                        cajaDAO.existeCierre(fecha));
            }

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());
        }

        if ("cierres".equals(accion)) {

            request.getRequestDispatcher("/cierres.jsp")
                    .forward(request, response);

        } else {

            request.getRequestDispatcher("/caja.jsp")
                    .forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String accion = request.getParameter("accion");

        try {

            if ("gasto".equals(accion)) {

                String concepto =
                        request.getParameter("concepto");

                String valorTexto =
                        request.getParameter("valor");

                if (valorTexto == null || valorTexto.isBlank()) {

                    throw new SQLException(
                            "Debe ingresar el valor del gasto.");
                }

                BigDecimal valor = new BigDecimal(valorTexto);

                Gasto gasto = new Gasto(concepto, valor);

                if (!cajaDAO.registrarGasto(gasto)) {

                    throw new SQLException(
                            "No se pudo registrar el gasto.");
                }

                response.sendRedirect(
                        request.getContextPath()
                        + "/caja?mensaje=gasto");

                return;

            } else if ("cerrar".equals(accion)) {

                LocalDate fecha = cajaDAO.obtenerFechaActual();

                if (!cajaDAO.realizarCierre(fecha)) {

                    throw new SQLException(
                            "No se pudo realizar el cierre.");
                }

                response.sendRedirect(
                        request.getContextPath()
                        + "/caja?mensaje=cierre");

                return;

            } else {

                throw new SQLException("Acción no válida.");
            }

        } catch (NumberFormatException e) {

            request.setAttribute("error",
                    "Ingrese un valor numérico válido.");

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());
        }

        doGet(request, response);
    }
}