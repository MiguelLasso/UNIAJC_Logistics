package com.uniajc.logistics;

import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.PedidoRechazadoException;
import com.uniajc.logistics.shipping.EnvioEstandar;
import com.uniajc.logistics.shipping.EnvioExpress;
import com.uniajc.logistics.shipping.EstrategiaEnvio;
import com.uniajc.logistics.shipping.RetiroEnPunto;
import com.uniajc.logistics.validation.ValidadorCobertura;
import com.uniajc.logistics.validation.ValidadorFraude;
import com.uniajc.logistics.validation.ValidadorPedido;
import com.uniajc.logistics.validation.ValidadorStock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UniajcLogisticsTest {

    private Cliente clienteValido;
    private Pedido pedidoBase;

    @BeforeEach
    void setUp() {
        Direccion direccion = new Direccion("Cali", "Valle del Cauca", "Colombia", "Av. Roosevelt # 36-10");
        clienteValido = new Cliente("CLI-01", "Sofía Mendoza", true, direccion);

        pedidoBase = new Pedido("PED-2026-01", clienteValido, new EnvioEstandar(10000, 2000));
        pedidoBase.agregarItem(new ItemPedido("SKU-LAP", "Laptop 14\"", 1, 2000000, 2.0));
    }

    // --- 1. Transiciones inválidas (State) ---

    @Test
    void noPermiteEnviarPedidoSinHaberSidoPreparado() {
        pedidoBase.pagar();
        assertThrows(EstadoInvalidoException.class, () -> pedidoBase.enviar());
    }

    @Test
    void noPermitePagarUnPedidoYaPagado() {
        pedidoBase.pagar();
        assertThrows(EstadoInvalidoException.class, () -> pedidoBase.pagar());
    }

    @Test
    void noPermiteCambiarEstadoDespuesDeEntregado() {
        pedidoBase.pagar();
        pedidoBase.preparar();
        pedidoBase.enviar();
        pedidoBase.entregar();

        assertThrows(EstadoInvalidoException.class, () -> pedidoBase.cancelar());
    }

    // --- 2. Fallos en la cadena de validación (Chain of Responsibility) ---

    @Test
    void rechazaPedidoCuandoNoHayStockSuficiente() {
        ValidadorPedido cadena = new ValidadorStock(Map.of("SKU-LAP", 0));
        assertThrows(PedidoRechazadoException.class, () -> cadena.validar(pedidoBase));
    }

    @Test
    void rechazaPedidoCuandoSuperaUmbralDeFraude() {
    Direccion direccion = new Direccion("Cali", "Valle del Cauca", "Colombia", "Av. Roosevelt # 36-10");
    Cliente clienteSinHistorial = new Cliente("CLI-02", "Cliente Nuevo", false, direccion);

    Pedido pedidoSospechoso = new Pedido("PED-2026-02", clienteSinHistorial, new EnvioEstandar(10000, 2000));
    pedidoSospechoso.agregarItem(new ItemPedido("SKU-LAP", "Laptop 14\"", 1, 2000000, 2.0));

    ValidadorPedido cadena = new ValidadorFraude(1000000);
    assertThrows(PedidoRechazadoException.class, () -> cadena.validar(pedidoSospechoso));
}

    @Test
    void rechazaPedidoCuandoCiudadNoTieneCobertura() {
        ValidadorPedido cadena = new ValidadorCobertura(Set.of("bogotá", "palmira"));
        assertThrows(PedidoRechazadoException.class, () -> cadena.validar(pedidoBase));
    }

    // --- 3. Cambio dinámico de estrategias (Strategy) ---

    @Test
    void recalculaTotalAlCambiarDinamicamenteEntreEstrategiasDeEnvio() {
        // Subtotal: 2,000,000 | Estándar: 10,000 + (2.0 * 2,000) = 14,000 -> Total: 2,014,000
        assertEquals(2014000.0, pedidoBase.getTotal(), 0.01);

        // Cambia a Express: (18000 * 1.8) + 3000 = 35400 -> Total: 2,035,400
        pedidoBase.cambiarEstrategiaEnvio(new EnvioExpress(18000, 3000));
        assertEquals(2035400.0, pedidoBase.getTotal(), 0.01);

        // Cambia a Retiro en Punto: 0.0 -> Total: 2,000,000
        pedidoBase.cambiarEstrategiaEnvio(new RetiroEnPunto());
        assertEquals(2000000.0, pedidoBase.getTotal(), 0.01);
    }

    @Test
    void noPermiteCambiarEstrategiaDeEnvioDespuesDePagar() {
        pedidoBase.pagar();
        assertThrows(EstadoInvalidoException.class,
                () -> pedidoBase.cambiarEstrategiaEnvio(new EnvioExpress(18000, 3000)));
    }

    // --- 4. Cumplimiento del Principio Abierto/Cerrado (OCP) ---

    @Test
    void permiteNuevaEstrategiaSinModificarClasesExistentes() {
    EstrategiaEnvio envioDron = new EstrategiaEnvio() {
        @Override
        public String getNombre() {
            return "Envío Dron";
        }

        @Override
        public double calcularCostoEnvio(Pedido pedido) {
            return 25000.0;
        }
    };

    pedidoBase.cambiarEstrategiaEnvio(envioDron);

    assertEquals("Envío Dron", pedidoBase.getEstrategiaEnvio().getNombre());
    assertEquals(2025000.0, pedidoBase.getTotal(), 0.01);
}
}