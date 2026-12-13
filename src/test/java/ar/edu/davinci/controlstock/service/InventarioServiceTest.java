package ar.edu.davinci.controlstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.AlertaStock;
import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.entity.Existencia;
import ar.edu.davinci.controlstock.entity.MovimientoStock;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.entity.TipoMovimiento;
import ar.edu.davinci.controlstock.repository.AlertaStockRepository;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.DepositoRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;
import ar.edu.davinci.controlstock.repository.MovimientoStockRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@ActiveProfiles("test")
@Transactional
class InventarioServiceTest {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private DepositoRepository depositoRepository;

    @Autowired
    private ExistenciaRepository existenciaRepository;

    @Autowired
    private MovimientoStockRepository movimientoStockRepository;

    @Autowired
    private AlertaStockRepository alertaStockRepository;

    private Producto yerba;
    private Deposito central;
    private Deposito norte;

    @BeforeEach
    void prepararDatos() {
        Categoria almacen = categoriaRepository.save(new Categoria("Almacén", "Productos de almacén"));
        yerba = productoRepository.save(new Producto("ALM-001", "Yerba 1 kg", almacen));
        central = depositoRepository.save(new Deposito("Central", "Av. Siempreviva 123"));
        norte = depositoRepository.save(new Deposito("Norte", "Calle Falsa 456"));
    }

    @Test
    void egresoMenorAlStock_descuentaYGuardaElMovimiento() {
        Existencia existencia = existenciaRepository.save(new Existencia(yerba, central, 20, 5));

        MovimientoStock movimiento = inventarioService.registrarEgreso(existencia.getId(), 8, "Venta");

        assertEquals(12, existenciaRepository.findById(existencia.getId()).get().getCantidad());
        assertEquals(1, movimientoStockRepository.count());
        assertEquals(8, movimiento.getCantidad());
        assertEquals(0, alertaStockRepository.count());
    }

    @Test
    void egresoMayorAlStock_lanzaExcepcionYNoGuardaNada() {
        Existencia existencia = existenciaRepository.save(new Existencia(yerba, central, 10, 3));

        assertThrows(StockInsuficienteException.class,
                () -> inventarioService.registrarEgreso(existencia.getId(), 15, "Venta"));

        assertEquals(10, existenciaRepository.findById(existencia.getId()).get().getCantidad());
        assertEquals(0, movimientoStockRepository.count());
    }

    @Test
    void egresoQueDejaElStockJustoEnElMinimo_generaUnaAlerta() {
        Existencia existencia = existenciaRepository.save(new Existencia(yerba, norte, 10, 3));

        MovimientoStock movimiento = inventarioService.registrarEgreso(existencia.getId(), 7, "Venta");

        assertEquals(1, alertaStockRepository.count());
        AlertaStock alerta = alertaStockRepository.findAll().get(0);
        assertEquals(3, alerta.getStockAlMomento());
        assertEquals(movimiento.getId(), alerta.getMovimiento().getId());
    }

    @Test
    void hayStockEnOtroDepositoPeroNoEnElElegido_seRechaza() {
        existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        Existencia enNorte = existenciaRepository.save(new Existencia(yerba, norte, 5, 2));

        assertThrows(StockInsuficienteException.class,
                () -> inventarioService.registrarEgreso(enNorte.getId(), 10, "Venta"));

        assertEquals(5, existenciaRepository.findById(enNorte.getId()).get().getCantidad());
    }

    @Test
    void egresoConCantidadCero_seRechaza() {
        Existencia existencia = existenciaRepository.save(new Existencia(yerba, central, 10, 3));

        assertThrows(IllegalArgumentException.class,
                () -> inventarioService.registrarEgreso(existencia.getId(), 0, "Venta"));

        assertEquals(10, existenciaRepository.findById(existencia.getId()).get().getCantidad());
    }

    @Test
    void ingreso_sumaLaCantidadYGuardaElMovimiento() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));

        MovimientoStock m = inventarioService.registrarIngreso(e.getId(), 15, "Compra a proveedor");

        assertEquals(35, existenciaRepository.findById(e.getId()).get().getCantidad());
        assertEquals(TipoMovimiento.INGRESO, m.getTipo());
        assertEquals(15, m.getCantidad());
        assertEquals(1, movimientoStockRepository.count());
    }

    @Test
    void ingresoConCantidadCero_seRechaza() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));

        assertThrows(IllegalArgumentException.class,
                () -> inventarioService.registrarIngreso(e.getId(), 0, "Compra a proveedor"));
        assertEquals(20, existenciaRepository.findById(e.getId()).get().getCantidad());
        assertEquals(0, movimientoStockRepository.count());
    }

    @Test
    void ingresoQueDejaElStockTodaviaBajo_noGeneraAlerta() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, norte, 0, 5));

        inventarioService.registrarIngreso(e.getId(), 3, "Compra a proveedor");

        assertEquals(3, existenciaRepository.findById(e.getId()).get().getCantidad());
        assertEquals(0, alertaStockRepository.count());
    }

    @Test
    void ingresoEnProductoDadoDeBaja_seRechaza() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 0, 5));
        yerba.setActivo(false);
        productoRepository.save(yerba);

        assertThrows(OperacionNoPermitidaException.class,
                () -> inventarioService.registrarIngreso(e.getId(), 10, "Compra a proveedor"));
        assertEquals(0, existenciaRepository.findById(e.getId()).get().getCantidad());
    }

    @Test
    void transferencia_mueveLaCantidadYGuardaDosMovimientos() {
        Existencia origen = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        Existencia destino = existenciaRepository.save(new Existencia(yerba, norte, 5, 2));

        inventarioService.registrarTransferencia(origen.getId(), norte.getId(), 8);

        int enOrigen = existenciaRepository.findById(origen.getId()).get().getCantidad();
        int enDestino = existenciaRepository.findById(destino.getId()).get().getCantidad();
        assertEquals(12, enOrigen);
        assertEquals(13, enDestino);
        assertEquals(25, enOrigen + enDestino); // el total del producto no cambia
        assertEquals(2, movimientoStockRepository.count());
    }

    @Test
    void transferenciaMayorAlStock_noCambiaNingunDeposito() {
        Existencia origen = existenciaRepository.save(new Existencia(yerba, central, 10, 3));
        Existencia destino = existenciaRepository.save(new Existencia(yerba, norte, 5, 2));

        assertThrows(StockInsuficienteException.class,
                () -> inventarioService.registrarTransferencia(origen.getId(), norte.getId(), 15));
        assertEquals(10, existenciaRepository.findById(origen.getId()).get().getCantidad());
        assertEquals(5, existenciaRepository.findById(destino.getId()).get().getCantidad());
        assertEquals(0, movimientoStockRepository.count());
    }

    @Test
    void transferenciaAUnDepositoDondeNoEstaAsignado_seRechaza() {
        Existencia origen = existenciaRepository.save(new Existencia(yerba, central, 10, 3));

        assertThrows(OperacionNoPermitidaException.class,
                () -> inventarioService.registrarTransferencia(origen.getId(), norte.getId(), 5));
        assertEquals(10, existenciaRepository.findById(origen.getId()).get().getCantidad());
        assertEquals(0, movimientoStockRepository.count());
    }

    @Test
    void transferenciaAlMismoDeposito_seRechaza() {
        Existencia origen = existenciaRepository.save(new Existencia(yerba, central, 10, 3));

        assertThrows(OperacionNoPermitidaException.class,
                () -> inventarioService.registrarTransferencia(origen.getId(), central.getId(), 5));
        assertEquals(10, existenciaRepository.findById(origen.getId()).get().getCantidad());
    }

    @Test
    void transferenciaQueDejaElOrigenBajo_generaAlertaSoloEnElOrigen() {
        Existencia origen = existenciaRepository.save(new Existencia(yerba, central, 10, 3));
        existenciaRepository.save(new Existencia(yerba, norte, 0, 10));

        inventarioService.registrarTransferencia(origen.getId(), norte.getId(), 8);

        // Central queda en 2 (mínimo 3): alerta. Norte queda en 8 (mínimo 10): sigue
        // bajo, pero recibió mercadería
        assertEquals(1, alertaStockRepository.count());
        AlertaStock alerta = alertaStockRepository.findAll().get(0);
        assertEquals(origen.getId(), alerta.getExistencia().getId());
        assertEquals(2, alerta.getStockAlMomento());
    }

    @Test
    void historial_filtraPorTipo() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        inventarioService.registrarEgreso(e.getId(), 3, "Venta");
        inventarioService.registrarIngreso(e.getId(), 10, "Compra a proveedor");

        Page<MovimientoStock> ingresos = inventarioService.listarMovimientos(
                null, TipoMovimiento.INGRESO, null, null, null, PageRequest.of(0, 10));

        assertEquals(1, ingresos.getTotalElements());
        assertEquals(TipoMovimiento.INGRESO, ingresos.getContent().get(0).getTipo());
    }

    @Test
    void historial_filtraPorDeposito() {
        Existencia enCentral = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        Existencia enNorte = existenciaRepository.save(new Existencia(yerba, norte, 20, 5));
        inventarioService.registrarEgreso(enCentral.getId(), 1, "Venta");
        inventarioService.registrarEgreso(enNorte.getId(), 1, "Venta");
        inventarioService.registrarEgreso(enNorte.getId(), 1, "Venta");

        Page<MovimientoStock> deNorte = inventarioService.listarMovimientos(
                norte.getId(), null, null, null, null, PageRequest.of(0, 10));

        assertEquals(2, deNorte.getTotalElements());
    }

    @Test
    void historial_muestraPrimeroLoMasNuevo() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        inventarioService.registrarEgreso(e.getId(), 1, "Venta");
        MovimientoStock ultimo = inventarioService.registrarIngreso(e.getId(), 5, "Compra a proveedor");

        Page<MovimientoStock> todos = inventarioService.listarMovimientos(
                null, null, null, null, null, PageRequest.of(0, 10));

        assertEquals(ultimo.getId(), todos.getContent().get(0).getId());
    }

    @Test
    void historial_hastaIncluyeTodoElDia() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        inventarioService.registrarEgreso(e.getId(), 1, "Venta");
        LocalDate hoy = LocalDate.now();

        // "desde hoy hasta hoy" tiene que incluir lo que pasó hoy, a cualquier hora
        Page<MovimientoStock> deHoy = inventarioService.listarMovimientos(
                null, null, null, hoy, hoy, PageRequest.of(0, 10));

        assertEquals(1, deHoy.getTotalElements());
    }

    @Test
    void historial_conFechasQueNoIncluyenHoy_noDevuelveNada() {
        Existencia e = existenciaRepository.save(new Existencia(yerba, central, 20, 5));
        inventarioService.registrarEgreso(e.getId(), 1, "Venta");
        LocalDate hoy = LocalDate.now();

        Page<MovimientoStock> desdeManiana = inventarioService.listarMovimientos(
                null, null, null, hoy.plusDays(1), null, PageRequest.of(0, 10));
        Page<MovimientoStock> hastaAyer = inventarioService.listarMovimientos(
                null, null, null, null, hoy.minusDays(1), PageRequest.of(0, 10));

        assertEquals(0, desdeManiana.getTotalElements());
        assertEquals(0, hastaAyer.getTotalElements());
    }
}