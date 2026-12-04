package com.uniajc.logistics;

import com.uniajc.logistics.command.AplicarDescuentoCommand;
import com.uniajc.logistics.command.CambiarDireccionCommand;
import com.uniajc.logistics.command.GestorComandosPedido;
import com.uniajc.logistics.model.Cliente;
import com.uniajc.logistics.model.Direccion;
import com.uniajc.logistics.model.EstadoInvalidoException;
import com.uniajc.logistics.model.ItemPedido;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.model.PedidoRechazadoException;
import com.uniajc.logistics.observer.AuditoriaLogger;
import com.uniajc.logistics.observer.BodegaListener;
import com.uniajc.logistics.observer.ClienteNotificador;
import com.uniajc.logistics.shipping.EnvioEstandar;
import com.uniajc.logistics.shipping.EnvioExpress;
import com.uniajc.logistics.shipping.EnvioInternacional;
import com.uniajc.logistics.shipping.EstrategiaEnvio;
import com.uniajc.logistics.shipping.RetiroEnPunto;
import com.uniajc.logistics.validation.ValidadorPedido;

import java.util.Scanner;
import java.util.Map;
import java.util.function.Supplier;

public class ConsolaPedido {

    private static final Map<String, Supplier<EstrategiaEnvio>> ESTRATEGIAS_ENVIO = Map.of(
            "1", () -> new EnvioEstandar(10000, 1000),
            "2", () -> new EnvioExpress(18000, 2500),
            "3", () -> new EnvioInternacional(45000, 6000),
            "4", RetiroEnPunto::new
    );

    private final GestorComandosPedido gestorComandos;
    private final ValidadorPedido pipelineValidacion;
    private final ClienteNotificador notificador;
    private final BodegaListener bodega;
    private final AuditoriaLogger auditoria;
    private final Scanner scanner;
    private Pedido pedido;

    public ConsolaPedido(
            GestorComandosPedido gestorComandos,
            ValidadorPedido pipelineValidacion,
            ClienteNotificador notificador,
            BodegaListener bodega,
            AuditoriaLogger auditoria) {
        this.gestorComandos = gestorComandos;
        this.pipelineValidacion = pipelineValidacion;
        this.notificador = notificador;
        this.bodega = bodega;
        this.auditoria = auditoria;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        this.pedido = crearYValidarPedidoDesdeConsola();
        if (this.pedido == null) {
            return;
        }

        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenu();
            String opcion = scanner.nextLine().trim();

            try {
                ejecutando = manejarOpcion(opcion);
            } catch (EstadoInvalidoException | IllegalArgumentException e) {
                System.out.println("[AVISO] No se pudo completar la operacion: " + e.getMessage());
            }
        }

        mostrarResumenFinal();
    }

    private Pedido crearYValidarPedidoDesdeConsola() {
        while (true) {
            try {
                System.out.println("\n=== CREACION DE NUEVO PEDIDO - UNIAJC LOGISTICS ===");

                System.out.print("ID del cliente (ej. CLI-01): ");
                String idCliente = leerTextoNoVacio("ID del cliente");

                System.out.print("Nombre del cliente: ");
                String nombreCliente = leerTextoNoVacio("Nombre del cliente");

                System.out.print("Cliente verificado? (s/n): ");
                boolean verificado = leerConfirmacionSN();

                Direccion direccionCliente = solicitarDireccion("\n--- Direccion de entrega ---");

                Cliente cliente = new Cliente(idCliente, nombreCliente, verificado, direccionCliente);

                System.out.print("\nID del pedido (ej. PED-2026-02): ");
                String idPedido = leerTextoNoVacio("ID del pedido");

                EstrategiaEnvio estrategiaInicial = seleccionarEstrategiaEnvio();
                Pedido nuevoPedido = new Pedido(idPedido, cliente, estrategiaInicial);

                cargarItems(nuevoPedido);

                if (pipelineValidacion != null) {
                    pipelineValidacion.validar(nuevoPedido);
                    System.out.println("[OK] Pedido validado correctamente por la cadena de validacion.");
                }

                suscribirObservadores(nuevoPedido);
                System.out.println("[OK] Pedido " + nuevoPedido.getId() + " creado y listo para gestionar.");
                return nuevoPedido;

            } catch (PedidoRechazadoException | IllegalArgumentException e) {
                System.out.println("\n[RECHAZADO] " + e.getMessage());
                System.out.print("Desea intentar crear el pedido nuevamente? (s/n): ");
                if (!leerConfirmacionSN()) {
                    System.out.println("Operacion cancelada por el usuario.");
                    return null;
                }
            }
        }
    }

    private void cargarItems(Pedido targetPedido) {
        System.out.println("\n--- Agregar items al pedido ---");
        boolean agregarMas = true;
        int contador = 0;

        while (agregarMas) {
            System.out.print("SKU del producto: ");
            String sku = leerTextoNoVacio("SKU");

            System.out.print("Nombre del producto: ");
            String nombre = leerTextoNoVacio("Nombre del producto");

            int cantidad = leerEnteroPositivo("Cantidad: ");
            double precioUnitario = leerDoublePositivo("Precio unitario: ");
            double pesoKg = leerDoublePositivo("Peso en kg: ");

            targetPedido.agregarItem(new ItemPedido(sku, nombre, cantidad, precioUnitario, pesoKg));
            contador++;
            System.out.println("[OK] Item agregado (" + contador + " en el pedido).");

            System.out.print("Desea agregar otro item? (s/n): ");
            agregarMas = leerConfirmacionSN();
        }
    }

    private void suscribirObservadores(Pedido targetPedido) {
        if (notificador != null) {
            targetPedido.suscribirObservador(notificador);
        }
        if (bodega != null) {
            targetPedido.suscribirObservador(bodega);
        }
        if (auditoria != null) {
            targetPedido.suscribirObservador(auditoria);
        }
    }

    private void mostrarMenu() {
        System.out.println("\n=== UNIAJC LOGISTICS - GESTION DE PEDIDO ===");
        System.out.println("Pedido: " + pedido.getId()
                + " | Cliente: " + pedido.getCliente().getNombre()
                + " | Estado: " + pedido.getNombreEstado()
                + " | Envio: " + pedido.getEstrategiaEnvio().getNombre()
                + " | Total: $" + pedido.getTotal());
        System.out.println("Direccion actual: " + formatearDireccion(pedido.getDireccionDestino()));
        System.out.println("--------------------------------------------");
        System.out.println("1. Cambiar direccion de entrega (Command)");
        System.out.println("2. Aplicar descuento al pedido (Command)");
        System.out.println("3. Deshacer ultimo cambio de edicion (Undo)");
        System.out.println("4. Cambiar estrategia de envio (Strategy)");
        System.out.println("5. Avanzar estado: Pagar");
        System.out.println("6. Avanzar estado: Preparar");
        System.out.println("7. Avanzar estado: Enviar");
        System.out.println("8. Avanzar estado: Entregar");
        System.out.println("9. Cancelar pedido");
        System.out.println("0. Salir y ver resumen");
        System.out.print("Seleccione una opcion: ");
    }

    private boolean manejarOpcion(String opcion) {
        switch (opcion) {
            case "1":
                cambiarDireccion();
                return true;
            case "2":
                aplicarDescuento();
                return true;
            case "3":
                gestorComandos.deshacerUltimo();
                System.out.println("[OK] Ultimo cambio revertido.");
                return true;
            case "4":
                pedido.cambiarEstrategiaEnvio(seleccionarEstrategiaEnvio());
                System.out.println("[OK] Estrategia de envio actualizada.");
                return true;
            case "5":
                pedido.pagar();
                return true;
            case "6":
                pedido.preparar();
                return true;
            case "7":
                pedido.enviar();
                return true;
            case "8":
                pedido.entregar();
                return true;
            case "9":
                pedido.cancelar();
                return true;
            case "0":
                System.out.println("Saliendo de la consola de pedidos.");
                return false;
            default:
                System.out.println("[AVISO] Opcion no valida.");
                return true;
        }
    }

    private void cambiarDireccion() {
        Direccion nuevaDireccion = solicitarDireccion("\n--- Nueva direccion de entrega ---");
        gestorComandos.ejecutarComando(new CambiarDireccionCommand(pedido, nuevaDireccion));
        System.out.println("[OK] Direccion actualizada.");
    }

    private Direccion solicitarDireccion(String titulo) {
        System.out.println(titulo);
        System.out.print("Ciudad: ");
        String ciudad = leerTextoNoVacio("Ciudad");
        System.out.print("Departamento: ");
        String departamento = leerTextoNoVacio("Departamento");
        System.out.print("Pais: ");
        String pais = leerTextoNoVacio("Pais");
        System.out.print("Detalle (calle, numero, barrio): ");
        String detalle = leerTextoNoVacio("Detalle");
        return new Direccion(ciudad, departamento, pais, detalle);
    }

    private void aplicarDescuento() {
        double monto = leerDoublePositivo("Monto de descuento a aplicar: ");
        gestorComandos.ejecutarComando(new AplicarDescuentoCommand(pedido, monto));
        System.out.println("[OK] Descuento aplicado.");
    }

    private EstrategiaEnvio seleccionarEstrategiaEnvio() {
        while (true) {
            System.out.println("\nSeleccione estrategia de envio:");
            System.out.println("1. Estandar (10000 base, 1000/kg)");
            System.out.println("2. Express (18000 base, 2500/kg)");
            System.out.println("3. Internacional (45000 base, 6000/kg)");
            System.out.println("4. Retiro en Punto (0.0)");
            System.out.print("Opcion: ");
            String tipo = scanner.nextLine().trim();

            Supplier<EstrategiaEnvio> proveedor = ESTRATEGIAS_ENVIO.get(tipo);
            if (proveedor != null) {
                return proveedor.get();
            }
            System.out.println("[AVISO] Estrategia no valida. Intente de nuevo.");
        }
    }

    private void mostrarResumenFinal() {
        System.out.println("\n=== RESUMEN FINAL DEL PEDIDO ===");
        System.out.println("Estado final: " + pedido.getNombreEstado() + " | Total: " + pedido.getTotal());
        if (bodega != null) {
            System.out.println("Órdenes bodega: " + bodega.getOrdenesAlistamientoGeneradas());
        }
        if (auditoria != null) {
            System.out.println("Eventos auditados: " + auditoria.getHistorialEventos().size());
        }
    }

    private String leerTextoNoVacio(String campo) {
        while (true) {
            String valor = scanner.nextLine().trim();
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.print(campo + " no puede estar vacio. Intente de nuevo: ");
        }
    }

    private boolean leerConfirmacionSN() {
        while (true) {
            String resp = scanner.nextLine().trim().toLowerCase();
            if (resp.equals("s") || resp.equals("si") || resp.equals("sí")) {
                return true;
            }
            if (resp.equals("n") || resp.equals("no")) {
                return false;
            }
            System.out.print("Responda 's' o 'n': ");
        }
    }

    private int leerEnteroPositivo(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                if (valor > 0) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("[AVISO] Ingrese un numero entero mayor que 0.");
        }
    }

    private double leerDoublePositivo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = scanner.nextLine().trim().replace(",", ".");
            try {
                double valor = Double.parseDouble(entrada);
                if (valor >= 0) {
                    return valor;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("[AVISO] Ingrese un numero valido mayor o igual a 0.");
        }
    }

    private String formatearDireccion(Direccion dir) {
        if (dir == null) {
            return "Sin direccion";
        }
        return dir.getDetalle() + ", " + dir.getCiudad() + ", " + dir.getDepartamento() + " (" + dir.getPais() + ")";
    }
}