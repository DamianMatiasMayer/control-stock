package ar.edu.davinci.controlstock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.AlertaStock;
import ar.edu.davinci.controlstock.repository.AlertaStockRepository;

@Service
public class AlertaService {

    private final AlertaStockRepository alertaStockRepository;

    public AlertaService(AlertaStockRepository alertaStockRepository) {
        this.alertaStockRepository = alertaStockRepository;
    }

    public List<AlertaStock> listarPendientes() {
        return alertaStockRepository.findByAtendidaFalseOrderByFechaDesc();
    }

    @Transactional
    public AlertaStock atender(Long id) {
        AlertaStock alerta = alertaStockRepository.findById(id).orElse(null);
        if (alerta == null) {
            throw new DatoNoEncontradoException("La alerta no existe");
        }
        if (alerta.isAtendida()) {
            throw new OperacionNoPermitidaException("La alerta ya estaba atendida");
        }
        alerta.marcarComoAtendida();
        return alertaStockRepository.save(alerta);
    }
}