package com.uniajc.logistics.model;

public class PedidoRechazadoException extends RuntimeException {
    public PedidoRechazadoException(String motivo) {
        super(motivo);
    }
}