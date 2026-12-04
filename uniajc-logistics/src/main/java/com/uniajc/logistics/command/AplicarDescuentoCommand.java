package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Pedido;

public class AplicarDescuentoCommand implements ComandoPedido {
    private final Pedido pedido;
    private final double nuevoDescuentoMonto;
    private double descuentoAnterior;
    private boolean ejecutado;

    public AplicarDescuentoCommand(Pedido pedido, double nuevoDescuentoMonto) {
        this.pedido = pedido;
        this.nuevoDescuentoMonto = nuevoDescuentoMonto;
    }

    @Override
    public void ejecutar() {
        validarNoEnviado();
        this.descuentoAnterior = pedido.getDescuentoMonto();
        pedido.setDescuentoMonto(nuevoDescuentoMonto);
        this.ejecutado = true;
    }

    @Override
    public void deshacer() {
        validarNoEnviado();
        if (ejecutado) {
            pedido.setDescuentoMonto(descuentoAnterior);
            this.ejecutado = false;
        }
    }

    private void validarNoEnviado() {
        pedido.validarEdicion();
    }
}