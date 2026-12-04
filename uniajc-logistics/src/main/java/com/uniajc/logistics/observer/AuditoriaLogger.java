package com.uniajc.logistics.observer;

import com.uniajc.logistics.model.Pedido;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditoriaLogger implements Pedido.ObservadorPedido {
    private final List<Pedido.EventoCambioEstado> historialEventos = new ArrayList<>();

    @Override
    public void alCambiarEstado(Pedido.EventoCambioEstado evento) {
        historialEventos.add(evento);
    }

    public List<Pedido.EventoCambioEstado> getHistorialEventos() {
        return Collections.unmodifiableList(historialEventos);
    }
}