package com.uniajc.logistics.observer;

import com.uniajc.logistics.model.Pedido;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClienteNotificador implements Pedido.ObservadorPedido {
    private final List<String> notificacionesEnviadas = new ArrayList<>();

    @Override
    public void alCambiarEstado(Pedido.EventoCambioEstado evento) {
        String mensaje = String.format(
            "[Notificación Cliente] Pedido %s pasó de %s a %s (%s)",
            evento.pedidoId(), evento.estadoAnterior(), evento.estadoNuevo(), evento.timestamp()
        );
        notificacionesEnviadas.add(mensaje);
    }

    public List<String> getNotificacionesEnviadas() {
        return Collections.unmodifiableList(notificacionesEnviadas);
    }
}