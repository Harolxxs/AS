/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.controlador;

import com.esquinapp.dao.ProductoDAO;
import com.esquinapp.modelo.Producto;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/disponibilidad")
public class DisponibilidadServlet extends HttpServlet {

    private final ProductoDAO productoDAO =
            new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {

            request.setAttribute("productos",
                    productoDAO.consultarDisponibilidad());

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());
        }

        request.getRequestDispatcher("/disponibilidad.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            int idProducto = Integer.parseInt(
                    request.getParameter("idProducto"));

            String estado = request.getParameter("disponible");

            if (!"true".equals(estado)
                    && !"false".equals(estado)) {

                throw new SQLException("Estado inválido.");
            }

            boolean disponible =
                    Boolean.parseBoolean(estado);

            Producto producto =
                    productoDAO.buscarPorId(idProducto);

            if (producto == null) {

                throw new SQLException("El producto no existe.");
            }

            if (producto.isDisponible() == disponible) {

                throw new SQLException(
                        "El producto ya tiene ese estado.");
            }

            boolean resultado =
                    productoDAO.actualizarDisponibilidad(
                            idProducto, disponible);

            if (resultado) {

                response.sendRedirect(
                        request.getContextPath()
                        + "/disponibilidad?mensaje=actualizado");

                return;

            } else {

                request.setAttribute("error",
                        "No se modificó la disponibilidad.");
            }

        } catch (NumberFormatException e) {

            request.setAttribute("error",
                    "Identificador de producto inválido.");

        } catch (SQLException e) {

            request.setAttribute("error", e.getMessage());
        }

        doGet(request, response);
    }
}
