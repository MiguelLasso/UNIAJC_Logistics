package com.uniajc.logistics.command;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;

public class CambiarDireccionCommand implements ComandoPedido {
    private final Pedido pedido;
    private final Direccion nuevaDireccion;
    private Direccion direccionAnterior;
    private boolean ejecutado;

    public CambiarDireccionCommand(Pedido pedido, Direccion nuevaDireccion) {
        this.pedido = pedido;
        this.nuevaDireccion = nuevaDireccion;
    }

    @Override
    public void ejecutar() {
        validarNoEnviado();
        this.direccionAnterior = pedido.getDireccionDestino();
        pedido.setDireccionDestino(nuevaDireccion);
        this.ejecutado = true;
    }

    @Override
    public void deshacer() {
        validarNoEnviado();
        if (ejecutado) {
            pedido.setDireccionDestino(direccionAnterior);
            this.ejecutado = false;
        }
    }

    private void validarNoEnviado() {
        pedido.validarEdicion();
    }
}