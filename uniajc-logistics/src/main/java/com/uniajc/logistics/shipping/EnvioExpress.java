package com.uniajc.logistics.shipping;

import com.uniajc.logistics.model.Pedido;

public class EnvioExpress implements EstrategiaEnvio {
    private final double tarifaBase;
    private final double recargoPrioridadDespacho;

    public EnvioExpress(double tarifaBase, double recargoPrioridadDespacho) {
        this.tarifaBase = tarifaBase;
        this.recargoPrioridadDespacho = recargoPrioridadDespacho;
    }

    @Override
    public String getNombre() {
        return "Express";
    }

    @Override
    public double calcularCostoEnvio(Pedido pedido) {
        return (tarifaBase * 1.8) + recargoPrioridadDespacho;
    }
}