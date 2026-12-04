package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoPendiente implements EstadoPedido {
    @Override
    public String getNombre() { return "Pendiente"; }

    @Override
    public void pagar(Pedido pedido) {
        pedido.transicionarA(new EstadoPagado());
        pedido.notificarPago();
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Pendiente no puede pasar a EnPreparacion sin estar Pagado.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Pendiente no puede enviarse sin estar Pagado y EnPreparacion.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new EstadoInvalidoException("Un pedido Pendiente no puede marcarse como Entregado.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.transicionarA(new EstadoCancelado());
    }

    @Override
    public void validarEdicion(Pedido pedido) {
        // La edición está permitida mientras el pedido siga pendiente.
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        pedido.actualizarEstrategiaEnvio(estrategia);
    }
}
