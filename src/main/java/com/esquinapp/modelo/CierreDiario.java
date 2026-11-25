/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CierreDiario {

    private int idCierre;
    private LocalDate fecha;
    private BigDecimal ingresos;
    private BigDecimal gastos;
    private BigDecimal balance;

    public CierreDiario() {
    }

    public CierreDiario(LocalDate fecha,
                       BigDecimal ingresos,
                       BigDecimal gastos,
                       BigDecimal balance) {

        this.fecha = fecha;
        this.ingresos = ingresos;
        this.gastos = gastos;
        this.balance = balance;
    }

    public int getIdCierre() {
        return idCierre;
    }

    public void setIdCierre(int idCierre) {
        this.idCierre = idCierre;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public void setIngresos(BigDecimal ingresos) {
        this.ingresos = ingresos;
    }

    public BigDecimal getGastos() {
        return gastos;
    }

    public void setGastos(BigDecimal gastos) {
        this.gastos = gastos;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
