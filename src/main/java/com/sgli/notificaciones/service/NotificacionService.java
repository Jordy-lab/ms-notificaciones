package com.sgli.notificaciones.service;
import com.sgli.notificaciones.dto.*;
import com.sgli.notificaciones.entity.Notificacion;
import java.util.List;

public interface NotificacionService {
    NotificacionResponseDTO crear(NotificacionRequestDTO dto);
    NotificacionResponseDTO obtenerPorId(Long id);
    List<NotificacionResponseDTO> listarTodas();
    List<NotificacionResponseDTO> listarPorDestinatario(Long destinatarioRef);
    List<NotificacionResponseDTO> listarNoLeidasPorDestinatario(Long destinatarioRef);
    List<NotificacionResponseDTO> listarPorTipo(Notificacion.TipoNotificacion tipo);
    NotificacionResponseDTO marcarComoLeida(Long id);
    void marcarTodasComoLeidas(Long destinatarioRef);
    long contarNoLeidas(Long destinatarioRef);
    void eliminar(Long id);
}
