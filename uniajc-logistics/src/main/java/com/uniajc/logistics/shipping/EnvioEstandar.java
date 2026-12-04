package com.uniajc.logistics.shipping;

import com.uniajc.logistics.model.Pedido;

public class EnvioEstandar implements EstrategiaEnvio {
    private final double tarifaBase;
    private final double costoPorKg;

    public EnvioEstandar(double tarifaBase, double costoPorKg) {
        this.tarifaBase = tarifaBase;
        this.costoPorKg = costoPorKg;
    }

    @Override
    public String getNombre() {
        return "Estándar";
    }

    @Override
    public double calcularCostoEnvio(Pedido pedido) {
        return tarifaBase + (pedido.getPesoTotalKg() * costoPorKg);
    }
}