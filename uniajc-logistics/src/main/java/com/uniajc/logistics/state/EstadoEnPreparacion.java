package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoEnPreparacion implements EstadoPedido {
    @Override
    public String getNombre() { return "EnPreparacion"; }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya está Pagado.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya se encuentra EnPreparacion.");
    }

    @Override
    public void enviar(Pedido pedido) {
        pedido.transicionarA(new EstadoEnviado());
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
        // Se conserva la regla previa: se permite editar antes del despacho.
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        throw new EstadoInvalidoException("No se puede cambiar la modalidad de envío después de realizar el pago.");
    }
}
