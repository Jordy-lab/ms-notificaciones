package com.sgli.notificaciones.service;
import com.sgli.notificaciones.dto.*;
import com.sgli.notificaciones.entity.Notificacion;
import com.sgli.notificaciones.exception.RecursoNoEncontradoException;
import com.sgli.notificaciones.repository.NotificacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j @Service
public class NotificacionServiceImpl implements NotificacionService {
    private final NotificacionRepository notificacionRepository;

    @Autowired
    public NotificacionServiceImpl(NotificacionRepository notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override @Transactional
    public NotificacionResponseDTO crear(NotificacionRequestDTO dto) {
        log.info("Creando notificación tipo: {} para destinatario id: {}", dto.getTipo(), dto.getDestinatarioRef());
        Notificacion n = Notificacion.builder()
            .idProgramacionRef(dto.getIdProgramacionRef()).idLubricanteRef(dto.getIdLubricanteRef())
            .tipo(dto.getTipo()).mensaje(dto.getMensaje()).leida(false)
            .fechaGeneracion(LocalDateTime.now()).destinatarioRef(dto.getDestinatarioRef())
            .destinatarioNombre(dto.getDestinatarioNombre()).build();
        return toResponse(notificacionRepository.save(n));
    }

    @Override @Transactional(readOnly = true)
    public NotificacionResponseDTO obtenerPorId(Long id) {
        return notificacionRepository.findById(id).map(this::toResponse)
            .orElseThrow(() -> new RecursoNoEncontradoException("Notificación no encontrada con id: " + id));
    }

    @Override @Transactional(readOnly = true)
    public List<NotificacionResponseDTO> listarTodas() {
        return notificacionRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public List<NotificacionResponseDTO> listarPorDestinatario(Long destinatarioRef) {
        return notificacionRepository.findByDestinatarioRef(destinatarioRef).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public List<NotificacionResponseDTO> listarNoLeidasPorDestinatario(Long destinatarioRef) {
        return notificacionRepository.findByDestinatarioRefAndLeida(destinatarioRef, false).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public List<NotificacionResponseDTO> listarPorTipo(Notificacion.TipoNotificacion tipo) {
        return notificacionRepository.findByTipo(tipo).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override @Transactional
    public NotificacionResponseDTO marcarComoLeida(Long id) {
        log.info("Marcando notificación {} como leída", id);
        Notificacion n = notificacionRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Notificación no encontrada con id: " + id));
        n.setLeida(true);
        return toResponse(notificacionRepository.save(n));
    }

    @Override @Transactional
    public void marcarTodasComoLeidas(Long destinatarioRef) {
        log.info("Marcando todas las notificaciones como leídas para destinatario: {}", destinatarioRef);
        List<Notificacion> pendientes = notificacionRepository.findByDestinatarioRefAndLeida(destinatarioRef, false);
        pendientes.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(pendientes);
    }

    @Override @Transactional(readOnly = true)
    public long contarNoLeidas(Long destinatarioRef) {
        return notificacionRepository.countByDestinatarioRefAndLeidaFalse(destinatarioRef);
    }

    @Override @Transactional
    public void eliminar(Long id) {
        if (!notificacionRepository.existsById(id))
            throw new RecursoNoEncontradoException("Notificación no encontrada con id: " + id);
        notificacionRepository.deleteById(id);
    }

    private NotificacionResponseDTO toResponse(Notificacion n) {
        return NotificacionResponseDTO.builder().id(n.getId()).idProgramacionRef(n.getIdProgramacionRef())
            .idLubricanteRef(n.getIdLubricanteRef()).tipo(n.getTipo()).mensaje(n.getMensaje())
            .leida(n.getLeida()).fechaGeneracion(n.getFechaGeneracion())
            .destinatarioRef(n.getDestinatarioRef()).destinatarioNombre(n.getDestinatarioNombre()).build();
    }
}
