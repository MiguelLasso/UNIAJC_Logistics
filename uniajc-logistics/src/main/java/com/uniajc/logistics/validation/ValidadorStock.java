package com.uniajc.logistics.validation;

import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.PedidoRechazadoException;
import java.util.Map;

public class ValidadorStock extends ValidadorPedido {
    private final Map<String, Integer> inventarioPorSku;

    public ValidadorStock(Map<String, Integer> inventarioPorSku) {
        this.inventarioPorSku = inventarioPorSku;
    }

    @Override
    protected void verificar(Pedido pedido) {
        for (ItemPedido item : pedido.getItems()) {
            int disponible = inventarioPorSku.getOrDefault(item.getSku(), 0);
            if (disponible < item.getCantidad()) {
                throw new PedidoRechazadoException(
                    "Stock insuficiente para SKU " + item.getSku() +
                    " (solicitado: " + item.getCantidad() + ", disponible: " + disponible + ")"
                );
            }
        }
    }
}