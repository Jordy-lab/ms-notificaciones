package com.sgli.notificaciones.dto;
import com.sgli.notificaciones.entity.Notificacion;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class NotificacionResponseDTO {
    private Long id;
    private Long idProgramacionRef;
    private Long idLubricanteRef;
    private Notificacion.TipoNotificacion tipo;
    private String mensaje;
    private Boolean leida;
    private LocalDateTime fechaGeneracion;
    private Long destinatarioRef;
    private String destinatarioNombre;
}
