package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoPagado implements EstadoPedido {
    @Override
    public String getNombre() { return "Pagado"; }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya se encuentra Pagado.");
    }

    @Override
    public void preparar(Pedido pedido) {
        pedido.transicionarA(new EstadoEnPreparacion());
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido debe pasar a EnPreparacion antes de ser Enviado.");
    }

    @Override
    public void entregar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido debe ser Enviado antes de Entregarse.");
    }

    @Override
    public void cancelar(Pedido pedido) {
        pedido.transicionarA(new EstadoCancelado());
    }

    @Override
    public void validarEdicion(Pedido pedido) {
        // Se conserva la regla previa: dirección y descuento pueden editarse antes del despacho.
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        throw new EstadoInvalidoException("No se puede cambiar la modalidad de envío después de realizar el pago.");
    }
}
