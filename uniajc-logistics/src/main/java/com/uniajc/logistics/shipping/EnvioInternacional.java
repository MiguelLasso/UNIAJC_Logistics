package com.uniajc.logistics.shipping;

import com.uniajc.logistics.model.Pedido;

public class EnvioInternacional implements EstrategiaEnvio {
    private final double tarifaZonaGeografica;
    private final double recargoArancelario;

    public EnvioInternacional(double tarifaZonaGeografica, double recargoArancelario) {
        this.tarifaZonaGeografica = tarifaZonaGeografica;
        this.recargoArancelario = recargoArancelario;
    }

    @Override
    public String getNombre() {
        return "Internacional";
    }

    @Override
    public double calcularCostoEnvio(Pedido pedido) {
        return tarifaZonaGeografica + recargoArancelario;
    }
}