package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoEntregado implements EstadoPedido {
    @Override
    public String getNombre() { return "Entregado"; }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoInvalidoException("El estado Entregado es terminal y no admite modificaciones.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoInvalidoException("El estado Entregado es terminal y no admite modificaciones.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoInvalidoException("El estado Entregado es terminal y no admite modificaciones.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya fue Entregado.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new EstadoInvalidoException("El estado Entregado es terminal y no admite cancelación.");
    }

    @Override
    public void validarEdicion(Pedido pedido) {
        throw new EstadoInvalidoException("No se puede modificar un pedido entregado.");
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        throw new EstadoInvalidoException("No se puede cambiar el envío de un pedido entregado.");
    }
}
