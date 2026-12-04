package com.uniajc.logistics.model;

public class ItemPedido {
    private final String sku;
    private final String nombre;
    private final int cantidad;
    private final double precioUnitario;
    private final double pesoKgUnitario;

    public ItemPedido(String sku, String nombre, int cantidad, double precioUnitario, double pesoKgUnitario) {
        this.sku = sku;
        this.nombre = nombre;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.pesoKgUnitario = pesoKgUnitario;
    }

    public String getSku() { return sku; }
    public String getNombre() { return nombre; }
    public int getCantidad() { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getPesoKgUnitario() { return pesoKgUnitario; }

    public double getSubtotal() {
        return cantidad * precioUnitario;
    }

    public double getPesoTotalKg() {
        return cantidad * pesoKgUnitario;
    }
}