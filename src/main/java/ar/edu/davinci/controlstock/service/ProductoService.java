package ar.edu.davinci.controlstock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.entity.Producto;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ExistenciaRepository existenciaRepository;

    public ProductoService(ProductoRepository productoRepository,
                           CategoriaRepository categoriaRepository,
                           ExistenciaRepository existenciaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.existenciaRepository = existenciaRepository;
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAllByOrderByCodigoAsc();
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Producto crearProducto(String codigo, String nombre, Long categoriaId) {
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (productoRepository.findByCodigo(codigoNormalizado) != null) {
            throw new CodigoRepetidoException(codigoNormalizado);
        }
        Categoria categoria = buscarCategoria(categoriaId);
        Producto producto = new Producto(codigoNormalizado, nombre.trim(), categoria);
        return productoRepository.save(producto);
    }

    public Producto buscarProducto(Long id) {
        Producto producto = productoRepository.findById(id).orElse(null);
        if (producto == null) {
            throw new DatoNoEncontradoException("El producto no existe");
        }
        return producto;
    }

    @Transactional
    public Producto editarProducto(Long id, String nombre, Long categoriaId) {
        Producto producto = buscarProducto(id);
        producto.setNombre(nombre.trim());
        producto.setCategoria(buscarCategoria(categoriaId));
        return productoRepository.save(producto);
    }

    @Transactional
    public Producto cambiarEstado(Long id) {
        Producto producto = buscarProducto(id);
        // RN4: no se puede dar de baja un producto que todavía tiene stock en algún depósito
        if (producto.isActivo() && existenciaRepository.existsByProductoIdAndCantidadGreaterThan(id, 0)) {
            throw new OperacionNoPermitidaException("No se puede dar de baja " + producto.getCodigo()
                    + ": todavía tiene stock en algún depósito");
        }
        producto.setActivo(!producto.isActivo());
        return productoRepository.save(producto);
    }

    private Categoria buscarCategoria(Long categoriaId) {
        Categoria categoria = categoriaRepository.findById(categoriaId).orElse(null);
        if (categoria == null) {
            throw new DatoNoEncontradoException("La categoría no existe");
        }
        return categoria;
    }
}