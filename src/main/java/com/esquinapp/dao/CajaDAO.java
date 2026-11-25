/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.dao;

import com.esquinapp.config.ConexionBD;
import com.esquinapp.modelo.Gasto;
import com.esquinapp.modelo.CierreDiario;

import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CajaDAO {

    // Consultar ingresos del día
    public BigDecimal consultarIngresos(LocalDate fecha)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            return consultarIngresos(conexion, fecha);
        }
    }

    private BigDecimal consultarIngresos(Connection conexion,
                                        LocalDate fecha)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(monto), 0) "
                + "FROM pago WHERE DATE(fecha) = ? "
                + "AND estado = 'Registrado'";

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Registrar un gasto
    public boolean registrarGasto(Gasto gasto)
            throws SQLException {

        if (gasto.getConcepto() == null
                || gasto.getConcepto().isBlank()
                || gasto.getConcepto().trim().length() > 100) {

            throw new SQLException(
                    "El concepto del gasto no es válido.");
        }

        if (gasto.getValor() == null
                || gasto.getValor().signum() <= 0) {

            throw new SQLException(
                    "El valor debe ser mayor que cero.");
        }

        if (gasto.getValor().stripTrailingZeros().scale() > 2
                || gasto.getValor().compareTo(
                    new BigDecimal("99999999.99")) > 0) {

            throw new SQLException(
                    "El valor del gasto supera los límites permitidos.");
        }

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                bloquearCaja(conexion);

                Timestamp momento = obtenerMomentoActual(conexion);

                LocalDate fecha = momento.toLocalDateTime()
                                         .toLocalDate();

                if (existeCierre(conexion, fecha)) {

                    throw new SQLException(
                            "La jornada ya fue cerrada.");
                }

                String sql = "INSERT INTO gasto "
                        + "(concepto, valor, fecha) "
                        + "VALUES (?, ?, ?)";

                try (PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

                    ps.setString(1, gasto.getConcepto().trim());
                    ps.setBigDecimal(2, gasto.getValor());
                    ps.setTimestamp(3, momento);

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

    // Consultar gastos del día
    public List<Gasto> consultarGastos(LocalDate fecha)
            throws SQLException {

        List<Gasto> gastos = new ArrayList<>();

        String sql = "SELECT * FROM gasto "
                + "WHERE DATE(fecha) = ? "
                + "ORDER BY fecha DESC, idGasto DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Gasto gasto = new Gasto();

                    gasto.setIdGasto(rs.getInt("idGasto"));
                    gasto.setConcepto(rs.getString("concepto"));
                    gasto.setValor(rs.getBigDecimal("valor"));
                    gasto.setFecha(
                        rs.getTimestamp("fecha").toLocalDateTime()
                    );

                    gastos.add(gasto);
                }
            }
        }

        return gastos;
    }

    // Consultar total de gastos
    public BigDecimal consultarTotalGastos(LocalDate fecha)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            return consultarTotalGastos(conexion, fecha);
        }
    }

    private BigDecimal consultarTotalGastos(
            Connection conexion, LocalDate fecha)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(valor), 0) "
                + "FROM gasto WHERE DATE(fecha) = ?";

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Consultar resumen de ventas
    public List<Object[]> consultarResumenVentas(LocalDate fecha)
            throws SQLException {

        List<Object[]> resumen = new ArrayList<>();

        int unidadesTotales = 0;
        int pedidosTotales = 0;

        BigDecimal valorTotal = BigDecimal.ZERO;

        String condicion = " WHERE EXISTS ("
                + "SELECT 1 FROM pago pa "
                + "WHERE pa.idCuenta = p.idCuenta "
                + "AND DATE(pa.fecha) = ? "
                + "AND pa.estado = 'Registrado') ";

        String sql = "SELECT pr.nombre, "
                + "SUM(dp.cantidad) AS unidades, "
                + "SUM(dp.subtotal) AS valor "
                + "FROM pedido p "
                + "INNER JOIN detalle_pedido dp "
                + "ON p.idPedido = dp.idPedido "
                + "INNER JOIN producto pr "
                + "ON dp.idProducto = pr.idProducto "
                + condicion
                + "GROUP BY pr.idProducto, pr.nombre "
                + "ORDER BY pr.nombre";

        String sqlPedidos =
                "SELECT COUNT(DISTINCT p.idPedido) "
                + "FROM pedido p " + condicion;

        try (Connection conexion = ConexionBD.conectar()) {

            try (PreparedStatement ps =
                    conexion.prepareStatement(sql)) {

                ps.setDate(1, Date.valueOf(fecha));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        String nombre = rs.getString("nombre");
                        int unidades = rs.getInt("unidades");

                        BigDecimal valor =
                                rs.getBigDecimal("valor");

                        unidadesTotales += unidades;
                        valorTotal = valorTotal.add(valor);

                        resumen.add(new Object[]{
                            nombre, unidades, valor, null
                        });
                    }
                }
            }

            try (PreparedStatement ps =
                    conexion.prepareStatement(sqlPedidos)) {

                ps.setDate(1, Date.valueOf(fecha));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        pedidosTotales = rs.getInt(1);
                    }
                }
            }
        }

        resumen.add(0, new Object[]{
            "TOTAL",
            unidadesTotales,
            valorTotal,
            pedidosTotales
        });

        return resumen;
    }

    // Consultar balance diario
    public BigDecimal consultarBalance(LocalDate fecha)
            throws SQLException {

        BigDecimal ingresos = consultarIngresos(fecha);

        BigDecimal gastos = consultarTotalGastos(fecha);

        return ingresos.subtract(gastos);
    }

    // Verificar si existe un cierre para la fecha
    public boolean existeCierre(LocalDate fecha)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            return existeCierre(conexion, fecha);
        }
    }

    static boolean existeCierre(Connection conexion,
                               LocalDate fecha)
            throws SQLException {

        String sql = "SELECT idCierre FROM cierre_diario "
                + "WHERE fecha = ?";

        try (PreparedStatement ps =
                conexion.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }

    // Realizar cierre diario
    public boolean realizarCierre(LocalDate fecha)
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {

                bloquearCaja(conexion);

                LocalDate fechaActual =
                    obtenerMomentoActual(conexion)
                    .toLocalDateTime().toLocalDate();

                if (!fechaActual.equals(fecha)) {

                    throw new SQLException(
                            "Solo puede cerrarse la jornada actual.");
                }

                if (existeCierre(conexion, fecha)) {

                    throw new SQLException(
                            "La jornada ya fue cerrada.");
                }

                BigDecimal ingresos =
                        consultarIngresos(conexion, fecha);

                BigDecimal gastos =
                        consultarTotalGastos(conexion, fecha);

                BigDecimal balance =
                        ingresos.subtract(gastos);

                String sql = "INSERT INTO cierre_diario "
                        + "(fecha, ingresos, gastos, balance) "
                        + "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                        conexion.prepareStatement(sql)) {

                    ps.setDate(1, Date.valueOf(fecha));
                    ps.setBigDecimal(2, ingresos);
                    ps.setBigDecimal(3, gastos);
                    ps.setBigDecimal(4, balance);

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

    // Consultar historial de cierres
    public List<CierreDiario> listarCierres()
            throws SQLException {

        List<CierreDiario> cierres = new ArrayList<>();

        String sql = "SELECT * FROM cierre_diario "
                + "ORDER BY fecha DESC";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps =
                     conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                CierreDiario cierre = new CierreDiario();

                cierre.setIdCierre(rs.getInt("idCierre"));
                cierre.setFecha(
                    rs.getDate("fecha").toLocalDate()
                );
                cierre.setIngresos(
                    rs.getBigDecimal("ingresos")
                );
                cierre.setGastos(rs.getBigDecimal("gastos"));
                cierre.setBalance(rs.getBigDecimal("balance"));

                cierres.add(cierre);
            }
        }

        return cierres;
    }

    // Bloqueo común para pagos, gastos y cierres
    static void bloquearCaja(Connection conexion)
            throws SQLException {

        String sql = "SELECT idCaja FROM caja "
                + "WHERE idCaja = 1 FOR UPDATE";

        try (PreparedStatement ps =
                conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {

                throw new SQLException(
                        "No existe la caja principal.");
            }
        }
    }

    // Obtener la fecha y hora desde MySQL
    static Timestamp obtenerMomentoActual(Connection conexion)
            throws SQLException {

        String sql = "SELECT CURRENT_TIMESTAMP";

        try (PreparedStatement ps =
                conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();

            return rs.getTimestamp(1);
        }
    }

    // Consultar la fecha actual para el controlador
    public LocalDate obtenerFechaActual()
            throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            return obtenerMomentoActual(conexion)
                    .toLocalDateTime().toLocalDate();
        }
    }
}
