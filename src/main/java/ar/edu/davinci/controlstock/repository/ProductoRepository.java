package ar.edu.davinci.controlstock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.davinci.controlstock.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findAllByOrderByCodigoAsc();

    Producto findByCodigo(String codigo);

    boolean existsByCategoriaId(Long categoriaId);
}