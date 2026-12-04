package com.uniajc.logistics.model;

public class Cliente {
    private final String id;
    private final String nombre;
    private final boolean tieneHistorialPrevio;
    private Direccion direccionEntrega;

    public Cliente(String id, String nombre, boolean tieneHistorialPrevio, Direccion direccionEntrega) {
        this.id = id;
        this.nombre = nombre;
        this.tieneHistorialPrevio = tieneHistorialPrevio;
        this.direccionEntrega = direccionEntrega;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public boolean isTieneHistorialPrevio() { return tieneHistorialPrevio; }
    public Direccion getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(Direccion direccionEntrega) { this.direccionEntrega = direccionEntrega; }
}