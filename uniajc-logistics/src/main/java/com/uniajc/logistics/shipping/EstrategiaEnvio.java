package com.uniajc.logistics.shipping;

import com.uniajc.logistics.model.Pedido;

public interface EstrategiaEnvio {
    String getNombre();
    double calcularCostoEnvio(Pedido pedido);
}