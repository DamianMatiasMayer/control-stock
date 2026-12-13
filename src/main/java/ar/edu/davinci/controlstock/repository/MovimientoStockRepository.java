package ar.edu.davinci.controlstock.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.edu.davinci.controlstock.entity.MovimientoStock;
import ar.edu.davinci.controlstock.entity.TipoMovimiento;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {

    @Query("SELECT m FROM MovimientoStock m"
            + " WHERE (:depositoId IS NULL OR m.existencia.deposito.id = :depositoId)"
            + " AND (:tipo IS NULL OR m.tipo = :tipo)"
            + " AND (:texto IS NULL"
            + "      OR LOWER(m.existencia.producto.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))"
            + "      OR LOWER(m.existencia.producto.codigo) LIKE LOWER(CONCAT('%', :texto, '%')))"
            + " AND (:desde IS NULL OR m.fecha >= :desde)"
            + " AND (:hasta IS NULL OR m.fecha < :hasta)"
            + " ORDER BY m.fecha DESC, m.id DESC")
    Page<MovimientoStock> buscar(@Param("depositoId") Long depositoId,
                                 @Param("tipo") TipoMovimiento tipo,
                                 @Param("texto") String texto,
                                 @Param("desde") LocalDateTime desde,
                                 @Param("hasta") LocalDateTime hasta,
                                 Pageable pageable);
}