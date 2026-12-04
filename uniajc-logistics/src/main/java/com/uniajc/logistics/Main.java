package com.uniajc.logistics;

import com.uniajc.logistics.command.GestorComandosPedido;
import com.uniajc.logistics.observer.AuditoriaLogger;
import com.uniajc.logistics.observer.BodegaListener;
import com.uniajc.logistics.observer.ClienteNotificador;
import com.uniajc.logistics.validation.ValidadorCobertura;
import com.uniajc.logistics.validation.ValidadorFraude;
import com.uniajc.logistics.validation.ValidadorPedido;
import com.uniajc.logistics.validation.ValidadorStock;

import java.util.Map;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        // 1. Pipeline de validación (Chain of Responsibility)
        ValidadorPedido pipeline = new ValidadorStock(Map.of(
                "SKU-LAP", 10,
                "SKU-MOU", 25,
                "SKU-TEC", 15
        ));
        pipeline.establecerSiguiente(new ValidadorFraude(5000000))
                .establecerSiguiente(new ValidadorCobertura(Set.of("cali", "bogotá", "bogota", "palmira", "villa rica")));

        // 2. Observadores del ciclo de vida (Observer)
        ClienteNotificador notificador = new ClienteNotificador();
        BodegaListener bodega = new BodegaListener();
        AuditoriaLogger auditoria = new AuditoriaLogger();

        // 3. Gestor de comandos e inicio interactivo por consola
        GestorComandosPedido gestorComandos = new GestorComandosPedido();
       ConsolaPedido consola = new ConsolaPedido(gestorComandos, pipeline, notificador, bodega, auditoria);
        consola.iniciar();
    }
}