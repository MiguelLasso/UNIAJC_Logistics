package com.uniajc.logistics.shipping;

import com.uniajc.logistics.model.Pedido;

public class RetiroEnPunto implements EstrategiaEnvio {
    @Override
    public String getNombre() {
        return "Retiro en Punto";
    }

    @Override
    public double calcularCostoEnvio(Pedido pedido) {
        return 0.0;
    }
}