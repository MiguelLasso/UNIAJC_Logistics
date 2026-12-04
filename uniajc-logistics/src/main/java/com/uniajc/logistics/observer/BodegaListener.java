package com.uniajc.logistics.observer;

import com.uniajc.logistics.model.Pedido;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BodegaListener implements Pedido.ObservadorPedido {
    private final List<String> ordenesAlistamientoGeneradas = new ArrayList<>();

    @Override
    public void alCambiarEstado(Pedido.EventoCambioEstado evento) {
        // La bodega no necesita inspeccionar ni comparar nombres de estados.
    }

    @Override
    public void alPagar(String pedidoId) {
        ordenesAlistamientoGeneradas.add("ALISTAMIENTO-PEDIDO-" + pedidoId);
    }

    public List<String> getOrdenesAlistamientoGeneradas() {
        return Collections.unmodifiableList(ordenesAlistamientoGeneradas);
    }
}
