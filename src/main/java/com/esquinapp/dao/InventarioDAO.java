/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.dao;

/**
 *
 * @author harol
 */
import com.esquinapp.config.ConexionBD;
import com.esquinapp.modelo.Insumo;
import com.esquinapp.modelo.MovimientoInventario;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    // Verificar si el insumo ya existe
    public boolean existeInsumo(String nombre, String unidad)
            throws SQLException {

        String sql = "SELECT idInsumo FROM insumo "
                + "WHERE nombre = ? AND unidad = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, unidad);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Registrar un nuevo insumo
    public boolean registrarInsumo(Insumo insumo)
            throws SQLException {

        if (insumo.getNombre() == null
                || insumo.getNombre().isBlank()
                || insumo.getUnidad() == null
                || insumo.getUnidad().isBlank()) {

            throw new SQLException(
                    "El nombre y la unidad son obligatorios.");
        }

        if (insumo.getExistencia() == null
                || insumo.getExistencia().signum() < 0) {

            throw new SQLException(
                    "La existencia inicial no puede ser negativa.");
        }

        if (existeInsumo(insumo.getNombre().trim(),
                         insumo.getUnidad().trim())) {

            throw new SQLException("El insumo ya está registrado.");
        }

        String sql = "INSERT INTO insumo "
                + "(nombre, unidad, existencia) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, insumo.getNombre().trim());
            ps.setString(2, insumo.getUnidad().trim());
            ps.setBigDecimal(3, insumo.getExistencia());

            return ps.executeUpdate() > 0;
        }
    }

    // Consultar todos los insumos y sus existencias
    public List<Insumo> listarInsumos() throws SQLException {

        List<Insumo> insumos = new ArrayList<>();

        String sql = "SELECT * FROM insumo ORDER BY nombre";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Insumo insumo = new Insumo();

                insumo.setIdInsumo(rs.getInt("idInsumo"));
                insumo.setNombre(rs.getString("nombre"));
                insumo.setUnidad(rs.getString("unidad"));
                insumo.setExistencia(rs.getBigDecimal("existencia"));

                insumos.add(insumo);
            }
        }

        return insumos;
    }

    // Registrar una entrada o salida de inventario
    public boolean registrarMovimiento(MovimientoInventario movimiento)
            throws SQLException {

        BigDecimal cantidad = movimiento.getCantidad();
        String tipo = movimiento.getTipo();

        if (cantidad == null || cantidad.signum() <= 0) {
            throw new SQLException(
                    "La cantidad debe ser mayor que cero.");
        }

        if (cantidad.stripTrailingZeros().scale() > 3) {
            throw new SQLException(
                    "La cantidad admite máximo tres decimales.");
        }

        if (!"ENTRADA".equals(tipo) && !"SALIDA".equals(tipo)) {
            throw new SQLException("Tipo de movimiento inválido.");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                BigDecimal existencia;

                // Consultar existencia actual
                String sqlConsulta = "SELECT existencia FROM insumo "
                        + "WHERE idInsumo = ? FOR UPDATE";

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlConsulta)) {

                    ps.setInt(1, movimiento.getIdInsumo());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "El insumo no existe.");
                        }

                        existencia = rs.getBigDecimal("existencia");
                    }
                }

                BigDecimal nuevaExistencia;

                // Calcular la nueva existencia
                if ("ENTRADA".equals(tipo)) {

                    nuevaExistencia = existencia.add(cantidad);

                } else {

                    if (cantidad.compareTo(existencia) > 0) {
                        throw new SQLException(
                                "Existencias insuficientes.");
                    }

                    nuevaExistencia = existencia.subtract(cantidad);
                }

                // Actualizar existencia
                String sqlActualizar = "UPDATE insumo "
                        + "SET existencia = ? WHERE idInsumo = ?";

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlActualizar)) {

                    ps.setBigDecimal(1, nuevaExistencia);
                    ps.setInt(2, movimiento.getIdInsumo());

                    ps.executeUpdate();
                }

                // Guardar el movimiento
                String sqlMovimiento =
                        "INSERT INTO movimiento_inventario "
                        + "(idInsumo, tipo, cantidad) "
                        + "VALUES (?, ?, ?)";

                try (PreparedStatement ps =
                        conexion.prepareStatement(sqlMovimiento)) {

                    ps.setInt(1, movimiento.getIdInsumo());
                    ps.setString(2, tipo);
                    ps.setBigDecimal(3, cantidad);

                    ps.executeUpdate();
                }

                conexion.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();

                throw e;
            }
        }
    }

    // Consultar historial de entradas y salidas
    public List<MovimientoInventario> listarMovimientos()
            throws SQLException {

        List<MovimientoInventario> movimientos = new ArrayList<>();

        String sql = "SELECT * FROM movimiento_inventario "
                + "ORDER BY fecha DESC, idMovimiento DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                MovimientoInventario movimiento =
                        new MovimientoInventario();

                movimiento.setIdMovimiento(
                        rs.getInt("idMovimiento"));

                movimiento.setIdInsumo(rs.getInt("idInsumo"));
                movimiento.setTipo(rs.getString("tipo"));
                movimiento.setCantidad(rs.getBigDecimal("cantidad"));

                movimiento.setFecha(
                        rs.getTimestamp("fecha").toLocalDateTime());

                movimientos.add(movimiento);
            }
        }

        return movimientos;
    }

    // Consultar insumos agotados
    public List<Insumo> consultarAgotados() throws SQLException {

        List<Insumo> insumos = new ArrayList<>();

        String sql = "SELECT * FROM insumo "
                + "WHERE existencia = 0 ORDER BY nombre";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Insumo insumo = new Insumo();

                insumo.setIdInsumo(rs.getInt("idInsumo"));
                insumo.setNombre(rs.getString("nombre"));
                insumo.setUnidad(rs.getString("unidad"));
                insumo.setExistencia(rs.getBigDecimal("existencia"));

                insumos.add(insumo);
            }
        }

        return insumos;
    }
}
