package com.uniajc.logistics.state;

import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.Pedido;

public class EstadoEnviado implements EstadoPedido {
    @Override
    public String getNombre() { return "Enviado"; }

    @Override
    public void pagar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya fue Pagado y Enviado.");
    }

    @Override
    public void preparar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya salió de preparación y está Enviado.");
    }

    @Override
    public void enviar(Pedido pedido) {
        throw new EstadoInvalidoException("El pedido ya se encuentra Enviado.");
    }

    @Override
    public void entregar(Pedido pedido) {
        pedido.transicionarA(new EstadoEntregado());
    }

    @Override
    public void cancelar(Pedido pedido) {
        throw new EstadoInvalidoException("No se puede cancelar un pedido que ya fue Enviado.");
    }

    @Override
    public void validarEdicion(Pedido pedido) {
        throw new EstadoInvalidoException("No se puede modificar el pedido después de ser enviado.");
    }

    @Override
    public void cambiarEstrategiaEnvio(Pedido pedido, com.uniajc.logistics.shipping.EstrategiaEnvio estrategia) {
        throw new EstadoInvalidoException("No se puede cambiar el envío después del despacho.");
    }
}
