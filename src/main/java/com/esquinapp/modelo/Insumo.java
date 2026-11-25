/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.esquinapp.modelo;

import java.math.BigDecimal;

public class Insumo {

    private int idInsumo;
    private String nombre;
    private String unidad;
    private BigDecimal existencia;

    public Insumo() {
    }

    public Insumo(String nombre, String unidad, BigDecimal existencia) {
        this.nombre = nombre;
        this.unidad = unidad;
        this.existencia = existencia;
    }

    public int getIdInsumo() {
        return idInsumo;
    }

    public void setIdInsumo(int idInsumo) {
        this.idInsumo = idInsumo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidad() {
        return unidad;
    }

    public void setUnidad(String unidad) {
        this.unidad = unidad;
    }

    public BigDecimal getExistencia() {
        return existencia;
    }

    public void setExistencia(BigDecimal existencia) {
        this.existencia = existencia;
    }
}
