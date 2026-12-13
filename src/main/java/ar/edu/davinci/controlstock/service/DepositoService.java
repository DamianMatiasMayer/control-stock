package ar.edu.davinci.controlstock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.repository.DepositoRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;

@Service
public class DepositoService {

    private final DepositoRepository depositoRepository;
    private final ExistenciaRepository existenciaRepository;

    public DepositoService(DepositoRepository depositoRepository, ExistenciaRepository existenciaRepository) {
        this.depositoRepository = depositoRepository;
        this.existenciaRepository = existenciaRepository;
    }

    public List<Deposito> listarDepositos() {
        return depositoRepository.findAllByOrderByNombreAsc();
    }

    @Transactional
    public Deposito crearDeposito(String nombre, String direccion) {
        String nombreLimpio = nombre.trim();
        Deposito existente = depositoRepository.findByNombreIgnoreCase(nombreLimpio);
        if (existente != null) {
            throw new DepositoRepetidoException(existente.getNombre());
        }
        Deposito deposito = new Deposito(nombreLimpio, limpiarDireccion(direccion));
        return depositoRepository.save(deposito);
    }

    public Deposito buscarDeposito(Long id) {
        Deposito deposito = depositoRepository.findById(id).orElse(null);
        if (deposito == null) {
            throw new DatoNoEncontradoException("El depósito no existe");
        }
        return deposito;
    }

    @Transactional
    public Deposito editarDeposito(Long id, String nombre, String direccion) {
        Deposito deposito = buscarDeposito(id);
        String nombreLimpio = nombre.trim();
        Deposito existente = depositoRepository.findByNombreIgnoreCase(nombreLimpio);
        // Se puede dejar el mismo nombre, pero no usar el de OTRO depósito
        if (existente != null && !existente.getId().equals(id)) {
            throw new DepositoRepetidoException(existente.getNombre());
        }
        deposito.setNombre(nombreLimpio);
        deposito.setDireccion(limpiarDireccion(direccion));
        return depositoRepository.save(deposito);
    }

    @Transactional
    public Deposito cambiarEstado(Long id) {
        Deposito deposito = buscarDeposito(id);
        // Igual que la RN4: no se da de baja un depósito que todavía tiene mercadería
        if (deposito.isActivo() && existenciaRepository.existsByDepositoIdAndCantidadGreaterThan(id, 0)) {
            throw new OperacionNoPermitidaException("No se puede dar de baja " + deposito.getNombre()
                    + ": todavía tiene stock");
        }
        deposito.setActivo(!deposito.isActivo());
        return depositoRepository.save(deposito);
    }

    // La dirección es opcional: si viene vacía, se guarda null
    private String limpiarDireccion(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            return null;
        }
        return direccion.trim();
    }
}