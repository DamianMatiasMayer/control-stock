package ar.edu.davinci.controlstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.AlertaStock;
import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.entity.Existencia;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.repository.AlertaStockRepository;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.DepositoRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@ActiveProfiles("test")
@Transactional
class AlertaServiceTest {

    @Autowired
    private AlertaService alertaService;

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private AlertaStockRepository alertaStockRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private DepositoRepository depositoRepository;

    @Autowired
    private ExistenciaRepository existenciaRepository;

    private Existencia existencia;

    @BeforeEach
    void prepararDatos() {
        Categoria almacen = categoriaRepository.save(new Categoria("Almacén", "Productos de almacén"));
        Producto yerba = productoRepository.save(new Producto("ALM-001", "Yerba 1 kg", almacen));
        Deposito norte = depositoRepository.save(new Deposito("Norte", "Calle Falsa 456"));
        existencia = existenciaRepository.save(new Existencia(yerba, norte, 10, 3));
    }

    // Las alertas se crean como en la app real: con un egreso que deja el stock en el mínimo o por debajo
    private AlertaStock generarAlerta(int cantidadQueSale) {
        Long movimientoId = inventarioService.registrarEgreso(existencia.getId(), cantidadQueSale, "Venta").getId();
        return alertaStockRepository.findByMovimientoId(movimientoId);
    }

    @Test
    void listarPendientes_noIncluyeLasAtendidas() {
        AlertaStock primera = generarAlerta(7);   // 10 -> 3: queda en el mínimo
        AlertaStock segunda = generarAlerta(2);   // 3 -> 1: sigue bajo
        alertaService.atender(primera.getId());

        List<AlertaStock> pendientes = alertaService.listarPendientes();

        assertEquals(1, pendientes.size());
        assertEquals(segunda.getId(), pendientes.get(0).getId());
    }

    @Test
    void atender_marcaLaAlertaComoAtendida() {
        AlertaStock alerta = generarAlerta(7);

        alertaService.atender(alerta.getId());

        assertTrue(alertaStockRepository.findById(alerta.getId()).get().isAtendida());
    }

    @Test
    void atenderUnaAlertaYaAtendida_seRechaza() {
        AlertaStock alerta = generarAlerta(7);
        alertaService.atender(alerta.getId());

        assertThrows(OperacionNoPermitidaException.class,
                () -> alertaService.atender(alerta.getId()));
    }

    @Test
    void atenderUnaAlertaQueNoExiste_lanzaExcepcion() {
        assertThrows(DatoNoEncontradoException.class,
                () -> alertaService.atender(999L));
    }
}