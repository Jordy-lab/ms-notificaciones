package com.sgli.notificaciones.dto;
import com.sgli.notificaciones.entity.Notificacion;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NotificacionRequestDTO {
    private Long idProgramacionRef;
    private Long idLubricanteRef;

    @NotNull(message = "El tipo es obligatorio")
    private Notificacion.TipoNotificacion tipo;

    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 500)
    private String mensaje;

    private Long destinatarioRef;
    private String destinatarioNombre;
}
