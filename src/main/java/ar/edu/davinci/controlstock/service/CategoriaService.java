package ar.edu.davinci.controlstock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Categoria;
import ar.edu.davinci.controlstock.repository.CategoriaRepository;
import ar.edu.davinci.controlstock.repository.ProductoRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    public Categoria buscarCategoria(Long id) {
        Categoria categoria = categoriaRepository.findById(id).orElse(null);
        if (categoria == null) {
            throw new DatoNoEncontradoException("La categoría no existe");
        }
        return categoria;
    }

    @Transactional
    public Categoria crearCategoria(String nombre, String descripcion) {
        String nombreLimpio = nombre.trim();
        Categoria existente = categoriaRepository.findByNombreIgnoreCase(nombreLimpio);
        if (existente != null) {
            throw new CategoriaRepetidaException(existente.getNombre());
        }
        Categoria categoria = new Categoria(nombreLimpio, limpiarDescripcion(descripcion));
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria editarCategoria(Long id, String nombre, String descripcion) {
        Categoria categoria = buscarCategoria(id);
        String nombreLimpio = nombre.trim();
        Categoria existente = categoriaRepository.findByNombreIgnoreCase(nombreLimpio);
        // Se puede dejar el mismo nombre, pero no usar el de OTRA categoría
        if (existente != null && !existente.getId().equals(id)) {
            throw new CategoriaRepetidaException(existente.getNombre());
        }
        categoria.setNombre(nombreLimpio);
        categoria.setDescripcion(limpiarDescripcion(descripcion));
        return categoriaRepository.save(categoria);
    }

    @Transactional
    public Categoria eliminarCategoria(Long id) {
        Categoria categoria = buscarCategoria(id);
        // Solo se borra una categoría vacía: si tiene productos, quedarían sin categoría
        if (productoRepository.existsByCategoriaId(id)) {
            throw new OperacionNoPermitidaException("No se puede eliminar " + categoria.getNombre()
                    + ": tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
        return categoria;
    }

    // La descripción es opcional: si viene vacía, se guarda null
    private String limpiarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        return descripcion.trim();
    }
}