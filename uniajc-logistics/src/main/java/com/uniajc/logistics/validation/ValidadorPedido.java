package com.uniajc.logistics.validation;

import com.uniajc.logistics.model.Pedido;

public abstract class ValidadorPedido {
    private ValidadorPedido siguiente;

    public ValidadorPedido establecerSiguiente(ValidadorPedido siguiente) {
        this.siguiente = siguiente;
        return siguiente;
    }

    public void validar(Pedido pedido) {
        verificar(pedido);
        if (siguiente != null) {
            siguiente.validar(pedido);
        }
    }

    protected abstract void verificar(Pedido pedido);
}