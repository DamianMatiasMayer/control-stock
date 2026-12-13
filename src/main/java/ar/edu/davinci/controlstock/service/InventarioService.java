package ar.edu.davinci.controlstock.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.davinci.controlstock.entity.AlertaStock;
import ar.edu.davinci.controlstock.entity.Deposito;
import ar.edu.davinci.controlstock.entity.Existencia;
import ar.edu.davinci.controlstock.entity.MovimientoStock;
import ar.edu.davinci.controlstock.entity.TipoMovimiento;
import ar.edu.davinci.controlstock.repository.AlertaStockRepository;
import ar.edu.davinci.controlstock.repository.DepositoRepository;
import ar.edu.davinci.controlstock.repository.ExistenciaRepository;
import ar.edu.davinci.controlstock.repository.MovimientoStockRepository;

@Service
public class InventarioService {

    private final ExistenciaRepository existenciaRepository;
    private final MovimientoStockRepository movimientoStockRepository;
    private final AlertaStockRepository alertaStockRepository;
    private final DepositoRepository depositoRepository;
    private final List<ObservadorStock> observadores;

    public InventarioService(ExistenciaRepository existenciaRepository,
                             MovimientoStockRepository movimientoStockRepository,
                             AlertaStockRepository alertaStockRepository,
                             DepositoRepository depositoRepository,
                             List<ObservadorStock> observadores) {
        this.existenciaRepository = existenciaRepository;
        this.movimientoStockRepository = movimientoStockRepository;
        this.alertaStockRepository = alertaStockRepository;
        this.depositoRepository = depositoRepository;
        this.observadores = observadores;
    }

    public Page<Existencia> listarExistencias(Long depositoId, String texto, boolean soloStockBajo, Pageable pageable) {
        // Un texto vacío equivale a no filtrar por texto
        if (texto != null && texto.isBlank()) {
            texto = null;
        }
        Page<Existencia> resultado = existenciaRepository.buscar(depositoId, texto, soloStockBajo, pageable);

        // Si se pide una página que no existe (por ejemplo, la 99), se muestra la última
        if (pageable.getPageNumber() >= resultado.getTotalPages() && resultado.getTotalPages() > 0) {
            resultado = existenciaRepository.buscar(depositoId, texto, soloStockBajo,
                    pageable.withPage(resultado.getTotalPages() - 1));
        }
        return resultado;
    }

    public List<Deposito> listarDepositos() {
        return depositoRepository.findByActivoTrueOrderByNombreAsc();
    }

    public Existencia buscarExistencia(Long existenciaId) {
        Existencia existencia = existenciaRepository.findById(existenciaId).orElse(null);
        if (existencia == null) {
            throw new DatoNoEncontradoException("El stock seleccionado no existe");
        }
        return existencia;
    }

    // Los depósitos a los que se puede transferir: los otros donde está asignado el producto, si están activos
    public List<Existencia> listarDestinosDeTransferencia(Long existenciaId) {
        Existencia origen = buscarExistencia(existenciaId);
        List<Existencia> todas = existenciaRepository.findByProductoIdOrderByDepositoNombreAsc(origen.getProducto().getId());
        List<Existencia> destinos = new ArrayList<>();
        for (Existencia existencia : todas) {
            if (!existencia.getId().equals(origen.getId()) && existencia.getDeposito().isActivo()) {
                destinos.add(existencia);
            }
        }
        return destinos;
    }

    public Page<MovimientoStock> listarMovimientos(Long depositoId, TipoMovimiento tipo, String texto,
                                                   LocalDate desde, LocalDate hasta, Pageable pageable) {
        // Un texto vacío equivale a no filtrar por texto
        if (texto != null && texto.isBlank()) {
            texto = null;
        }
        // Las fechas se eligen por día: "desde" arranca a las 00:00 y "hasta" incluye todo ese día
        LocalDateTime desdeHora = null;
        if (desde != null) {
            desdeHora = desde.atStartOfDay();
        }
        LocalDateTime hastaHora = null;
        if (hasta != null) {
            hastaHora = hasta.plusDays(1).atStartOfDay();
        }
        return movimientoStockRepository.buscar(depositoId, tipo, texto, desdeHora, hastaHora, pageable);
    }

    public MovimientoStock buscarMovimiento(Long movimientoId) {
        MovimientoStock movimiento = movimientoStockRepository.findById(movimientoId).orElse(null);
        if (movimiento == null) {
            throw new DatoNoEncontradoException("El movimiento no existe");
        }
        return movimiento;
    }

    public AlertaStock buscarAlertaDelMovimiento(Long movimientoId) {
        return alertaStockRepository.findByMovimientoId(movimientoId);
    }

    @Transactional
    public MovimientoStock registrarEgreso(Long existenciaId, int cantidad, String motivo) {
        // RN3: la cantidad debe ser mayor a 0
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Existencia existencia = buscarExistencia(existenciaId);

        // RN1: no se puede sacar más de lo que hay en el depósito
        if (cantidad > existencia.getCantidad()) {
            throw new StockInsuficienteException(
                    existencia.getDeposito().getNombre(),
                    existencia.getCantidad(),
                    cantidad);
        }

        existencia.setCantidad(existencia.getCantidad() - cantidad);
        existenciaRepository.save(existencia);

        MovimientoStock movimiento = new MovimientoStock(existencia, TipoMovimiento.EGRESO, cantidad, motivo);
        movimientoStockRepository.save(movimiento);

        notificarObservadores(movimiento);

        return movimiento;
    }

    @Transactional
    public MovimientoStock registrarIngreso(Long existenciaId, int cantidad, String motivo) {
        // RN3: la cantidad debe ser mayor a 0
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Existencia existencia = buscarExistencia(existenciaId);

        // No se carga mercadería en un producto o depósito dado de baja
        if (!existencia.getProducto().isActivo() || !existencia.getDeposito().isActivo()) {
            throw new OperacionNoPermitidaException("El producto o el depósito está dado de baja");
        }

        existencia.setCantidad(existencia.getCantidad() + cantidad);
        existenciaRepository.save(existencia);

        MovimientoStock movimiento = new MovimientoStock(existencia, TipoMovimiento.INGRESO, cantidad, motivo);
        movimientoStockRepository.save(movimiento);

        notificarObservadores(movimiento);

        return movimiento;
    }

    @Transactional
    public MovimientoStock registrarTransferencia(Long origenId, Long depositoDestinoId, int cantidad) {
        // RN3: la cantidad debe ser mayor a 0
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
        }

        Existencia origen = buscarExistencia(origenId);

        if (origen.getDeposito().getId().equals(depositoDestinoId)) {
            throw new OperacionNoPermitidaException("El depósito de destino tiene que ser distinto del de origen");
        }

        // El producto tiene que estar asignado al depósito de destino
        Existencia destino = existenciaRepository.findByProductoIdAndDepositoId(
                origen.getProducto().getId(), depositoDestinoId);
        if (destino == null || !destino.getDeposito().isActivo()) {
            throw new OperacionNoPermitidaException("El producto no está asignado a ese depósito");
        }

        // RN1: no se puede sacar del origen más de lo que hay
        if (cantidad > origen.getCantidad()) {
            throw new StockInsuficienteException(origen.getDeposito().getNombre(), origen.getCantidad(), cantidad);
        }

        // Una transferencia son dos movimientos: sale del origen y entra al destino
        origen.setCantidad(origen.getCantidad() - cantidad);
        destino.setCantidad(destino.getCantidad() + cantidad);
        existenciaRepository.save(origen);
        existenciaRepository.save(destino);

        MovimientoStock salida = new MovimientoStock(origen, TipoMovimiento.EGRESO, cantidad,
                "Transferencia a " + destino.getDeposito().getNombre());
        MovimientoStock entrada = new MovimientoStock(destino, TipoMovimiento.INGRESO, cantidad,
                "Transferencia desde " + origen.getDeposito().getNombre());
        movimientoStockRepository.save(salida);
        movimientoStockRepository.save(entrada);

        notificarObservadores(salida);
        notificarObservadores(entrada);

        return salida;
    }

    private void notificarObservadores(MovimientoStock movimiento) {
        for (ObservadorStock observador : observadores) {
            observador.actualizar(movimiento);
        }
    }
}