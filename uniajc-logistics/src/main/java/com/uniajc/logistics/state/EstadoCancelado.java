package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoCancelado implements EstadoPedido {
    @Override
    public String getNombre() { return "Cancelado"; }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Cancelado no puede pagarse.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Cancelado no puede prepararse.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Cancelado no puede enviarse.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Cancelado no puede entregarse.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya está Cancelado.");
    }

    @Override
    public void validarEdicion(Pedido pedido) {
        throw new EstadoInvalidoException("No se puede modificar un pedido cancelado.");
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        throw new EstadoInvalidoException("No se puede cambiar el envío de un pedido cancelado.");
    }
}
