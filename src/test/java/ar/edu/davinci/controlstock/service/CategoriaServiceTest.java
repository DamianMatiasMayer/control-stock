package ar.edu.davinci.controlstock.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@SpringBootTest(properties = "controlstock.datos-demo=false")
@ActiveProfiles("test")
@Transactional
class CategoriaServiceTest {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Test
    void crearCategoria_limpiaElNombreYGuardaSinDescripcion() {
        Categoria categoria = categoriaService.crearCategoria("  Congelados  ", "   ");

        assertEquals("Congelados", categoria.getNombre());
        assertNull(categoria.getDescripcion());
    }

    @Test
    void crearCategoriaConNombreRepetido_lanzaExcepcion() {
        categoriaService.crearCategoria("Bebidas", null);

        assertThrows(CategoriaRepetidaException.class,
                () -> categoriaService.crearCategoria("bebidas", null));
        assertEquals(1, categoriaRepository.count());
    }

    @Test
    void editarSinCambiarElNombre_seGuarda() {
        Categoria categoria = categoriaService.crearCategoria("Bebidas", null);

        categoriaService.editarCategoria(categoria.getId(), "Bebidas", "Con y sin alcohol");

        assertEquals("Con y sin alcohol", categoriaRepository.findById(categoria.getId()).get().getDescripcion());
    }

    @Test
    void eliminarCategoriaConProductos_seRechaza() {
        Categoria almacen = categoriaService.crearCategoria("Almacén", null);
        productoRepository.save(new Producto("ALM-001", "Yerba 1 kg", almacen));

        assertThrows(OperacionNoPermitidaException.class,
                () -> categoriaService.eliminarCategoria(almacen.getId()));
        assertTrue(categoriaRepository.existsById(almacen.getId()));
    }

    @Test
    void eliminarCategoriaVacia_laBorra() {
        Categoria congelados = categoriaService.crearCategoria("Congelados", null);

        categoriaService.eliminarCategoria(congelados.getId());

        assertFalse(categoriaRepository.existsById(congelados.getId()));
    }
}