package com.uniajc.logistics.validation;

import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.PedidoRechazadoException;
import java.util.Set;

public class ValidadorCobertura extends ValidadorPedido {
    private final Set<String> ciudadesConCobertura;

    public ValidadorCobertura(Set<String> ciudadesConCobertura) {
        this.ciudadesConCobertura = ciudadesConCobertura;
    }

    @Override
    protected void verificar(Pedido pedido) {
        Direccion destino = pedido.getDireccionDestino();
        String claveDestino = destino.getCiudad().trim().toLowerCase();
        if (!ciudadesConCobertura.contains(claveDestino)) {
            throw new PedidoRechazadoException(
                "Sin cobertura logística hacia el destino: " + destino.getCiudad() + ", " + destino.getPais()
            );
        }
    }
}