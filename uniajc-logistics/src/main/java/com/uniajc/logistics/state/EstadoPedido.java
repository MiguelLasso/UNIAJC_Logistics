package com.uniajc.logistics.state;

import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.shipping.EstrategiaEnvio;

/** Cada estado define las operaciones permitidas sin consultar nombres ni flags. */
public interface EstadoPedido {
    String getNombre();
    void pagar(Pedido pedido);
    void preparar(Pedido pedido);
    void enviar(Pedido pedido);
    void entregar(Pedido pedido);
    void cancelar(Pedido pedido);
    void validarEdicion(Pedido pedido);
    void cambiarEstrategiaEnvio(Pedido pedido, EstrategiaEnvio estrategia);
}
