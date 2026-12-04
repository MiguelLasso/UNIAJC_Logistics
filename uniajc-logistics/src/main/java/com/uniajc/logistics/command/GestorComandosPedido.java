package com.uniajc.logistics.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class GestorComandosPedido {
    private final Deque<ComandoPedido> historial = new ArrayDeque<>();

    public void ejecutarComando(ComandoPedido comando) {
        comando.ejecutar();
        historial.push(comando);
    }

    public void deshacerUltimo() {
        if (!historial.isEmpty()) {
            ComandoPedido ultimo = historial.pop();
            ultimo.deshacer();
        }
    }
}