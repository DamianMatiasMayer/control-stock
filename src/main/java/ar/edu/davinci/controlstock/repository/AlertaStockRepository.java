package ar.edu.davinci.controlstock.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.davinci.controlstock.entity.AlertaStock;

public interface AlertaStockRepository extends JpaRepository<AlertaStock, Long> {

    AlertaStock findByMovimientoId(Long movimientoId);

    List<AlertaStock> findByAtendidaFalseOrderByFechaDesc();
}