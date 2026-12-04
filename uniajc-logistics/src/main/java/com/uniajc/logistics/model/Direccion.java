package com.uniajc.logistics.model;

public class Direccion {
    private final String ciudad;
    private final String departamento;
    private final String pais;
    private final String detalle;

    public Direccion(String ciudad, String departamento, String pais, String detalle) {
        this.ciudad = ciudad;
        this.departamento = departamento;
        this.pais = pais;
        this.detalle = detalle;
    }

    public String getCiudad() { return ciudad; }
    public String getDepartamento() { return departamento; }
    public String getPais() { return pais; }
    public String getDetalle() { return detalle; }
}