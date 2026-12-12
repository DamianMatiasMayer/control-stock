package ar.edu.davinci.controlstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.entity.Existencia;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.DepositoRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@ActiveProfiles("test")
@Transactional
class ProductoServiceTest {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private DepositoRepository depositoRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ExistenciaRepository existenciaRepository;

    private Categoria almacen;
    private Categoria bebidas;
    private Deposito central;

    @BeforeEach
    void prepararDatos() {
        almacen = categoriaRepository.save(new Categoria("Almacén", "Productos de almacén"));
        bebidas = categoriaRepository.save(new Categoria("Bebidas", "Bebidas sin alcohol"));
        central = depositoRepository.save(new Deposito("Central", "Av. Siempreviva 123"));
    }

    @Test
    void crearProducto_guardaElCodigoEnMayusculasYSinEspacios() {
        Producto producto = productoService.crearProducto(" alm-005 ", "Arroz 1 kg", almacen.getId());

        assertEquals("ALM-005", producto.getCodigo());
        assertTrue(producto.isActivo());
    }

    @Test
    void crearProductoConCodigoRepetido_lanzaExcepcion() {
        productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());

        assertThrows(CodigoRepetidoException.class,
                () -> productoService.crearProducto("alm-005", "Otro arroz", almacen.getId()));
        assertEquals(1, productoRepository.count());
    }

    @Test
    void editarProducto_cambiaNombreYCategoriaPeroNoElCodigo() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());

        productoService.editarProducto(producto.getId(), "Arroz largo fino 1 kg", bebidas.getId());

        Producto editado = productoRepository.findById(producto.getId()).get();
        assertEquals("ALM-005", editado.getCodigo());
        assertEquals("Arroz largo fino 1 kg", editado.getNombre());
        assertEquals("Bebidas", editado.getCategoria().getNombre());
    }

    @Test
    void bajaDeProductoConStock_seRechazaPorRN4() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());
        existenciaRepository.save(new Existencia(producto, central, 1, 5));

        assertThrows(OperacionNoPermitidaException.class,
                () -> productoService.cambiarEstado(producto.getId()));
        assertTrue(productoRepository.findById(producto.getId()).get().isActivo());
    }

    @Test
    void bajaDeProductoSinStock_loDesactiva() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());
        existenciaRepository.save(new Existencia(producto, central, 0, 5));

        productoService.cambiarEstado(producto.getId());

        assertFalse(productoRepository.findById(producto.getId()).get().isActivo());
    }

    @Test
    void asignarDeposito_creaLaExistenciaConCantidadCero() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());

        Existencia existencia = productoService.asignarDeposito(producto.getId(), central.getId(), 5);

        assertEquals(0, existencia.getCantidad());
        assertEquals(5, existencia.getStockMinimo());
        assertEquals(1, existenciaRepository.count());
    }

    @Test
    void asignarDosVecesAlMismoDeposito_seRechaza() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());
        productoService.asignarDeposito(producto.getId(), central.getId(), 5);

        assertThrows(OperacionNoPermitidaException.class,
                () -> productoService.asignarDeposito(producto.getId(), central.getId(), 3));
        assertEquals(1, existenciaRepository.count());
    }

    @Test
    void productoDadoDeBaja_noApareceEnElListadoDeStock() {
        Producto producto = productoService.crearProducto("ALM-005", "Arroz 1 kg", almacen.getId());
        productoService.asignarDeposito(producto.getId(), central.getId(), 5);
        assertEquals(1, existenciaRepository.buscar(null, null, false, PageRequest.of(0, 10)).getTotalElements());

        productoService.cambiarEstado(producto.getId());

        assertEquals(0, existenciaRepository.buscar(null, null, false, PageRequest.of(0, 10)).getTotalElements());
    }
}