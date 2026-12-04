package com.uniajc.logistics.model;

import com.uniajc.logistics.shipping.EstrategiaEnvio;
import com.uniajc.logistics.state.EstadoPedido;
import com.uniajc.logistics.state.EstadoPendiente;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pedido {
    public record EventoCambioEstado(String pedidoId, String estadoAnterior, String estadoNuevo, Instant timestamp) {}

    public interface ObservadorPedido {
        void alCambiarEstado(EventoCambioEstado evento);
        default void alPagar(String pedidoId) { }
    }

    private final String id;
    private final Cliente cliente;
    private final List<ItemPedido> items = new ArrayList<>();
    private final List<ObservadorPedido> observadores = new ArrayList<>();

    private EstadoPedido estadoActual;
    private EstrategiaEnvio estrategiaEnvio;
    private Direccion direccionDestino;
    private double descuentoMonto;

    public Pedido(String id, Cliente cliente, EstrategiaEnvio estrategiaEnvio) {
        this.id = id;
        this.cliente = cliente;
        this.estrategiaEnvio = estrategiaEnvio;
        this.direccionDestino = cliente.getDireccionEntrega();
        this.estadoActual = new EstadoPendiente();
    }

    public void agregarItem(ItemPedido item) {
        items.add(item);
    }

    public void suscribirObservador(ObservadorPedido observador) {
        observadores.add(observador);
    }

    public void cambiarEstrategiaEnvio(EstrategiaEnvio nuevaEstrategia) {
        estadoActual.cambiarEstrategiaEnvio(this, nuevaEstrategia);
    }

    /** Punto de escritura usado exclusivamente por el estado que autoriza el cambio. */
    public void actualizarEstrategiaEnvio(EstrategiaEnvio nuevaEstrategia) {
        this.estrategiaEnvio = java.util.Objects.requireNonNull(nuevaEstrategia, "La estrategia de envío es obligatoria.");
    }

    /** Delega la política de edición al objeto State activo. */
    public void validarEdicion() {
        estadoActual.validarEdicion(this);
    }

    /** Evento semántico: no es necesario comparar cadenas de estado en los observadores. */
    public void notificarPago() {
        for (ObservadorPedido observador : observadores) {
            observador.alPagar(id);
        }
    }

    public double getSubtotalItems() {
        return items.stream().mapToDouble(ItemPedido::getSubtotal).sum();
    }

    public double getPesoTotalKg() {
        return items.stream().mapToDouble(ItemPedido::getPesoTotalKg).sum();
    }

    public double getCostoEnvio() {
        return estrategiaEnvio.calcularCostoEnvio(this);
    }

    public double getTotal() {
        double bruto = getSubtotalItems() + getCostoEnvio() - descuentoMonto;
        return Math.max(0.0, bruto);
    }

    public void pagar() {
        estadoActual.pagar(this);
    }

    public void preparar() {
        estadoActual.preparar(this);
    }

    public void enviar() {
        estadoActual.enviar(this);
    }

    public void entregar() {
        estadoActual.entregar(this);
    }

    public void cancelar() {
        estadoActual.cancelar(this);
    }

    public void transicionarA(EstadoPedido nuevoEstado) {
        String estadoAnterior = this.estadoActual.getNombre();
        this.estadoActual = nuevoEstado;
        EventoCambioEstado evento = new EventoCambioEstado(id, estadoAnterior, nuevoEstado.getNombre(), Instant.now());
        for (ObservadorPedido obs : observadores) {
            obs.alCambiarEstado(evento);
        }
    }

    public String getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public List<ItemPedido> getItems() { return Collections.unmodifiableList(items); }
    public String getNombreEstado() { return estadoActual.getNombre(); }
    public EstrategiaEnvio getEstrategiaEnvio() { return estrategiaEnvio; }
    public Direccion getDireccionDestino() { return direccionDestino; }
    public void setDireccionDestino(Direccion direccionDestino) { this.direccionDestino = direccionDestino; }
    public double getDescuentoMonto() { return descuentoMonto; }
    public void setDescuentoMonto(double descuentoMonto) { this.descuentoMonto = descuentoMonto; }
}