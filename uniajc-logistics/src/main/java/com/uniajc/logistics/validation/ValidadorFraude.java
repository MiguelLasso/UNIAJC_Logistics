package com.uniajc.logistics.validation;

import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.PedidoRechazadoException;

public class ValidadorFraude extends ValidadorPedido {
    private final double umbralSospechoso;

    public ValidadorFraude(double umbralSospechoso) {
        this.umbralSospechoso = umbralSospechoso;
    }

    @Override
    protected void verificar(Pedido pedido) {
        boolean sinHistorial = !pedido.getCliente().isTieneHistorialPrevio();
        if (sinHistorial && pedido.getTotal() > umbralSospechoso) {
            throw new PedidoRechazadoException(
                "Alerta de fraude: monto (" + pedido.getTotal() +
                ") supera el umbral (" + umbralSospechoso + ") para cliente sin historial previo."
            );
        }
    }
}