package com.sgli.notificaciones.entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "notificaciones")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_programacion_ref") private Long idProgramacionRef;
    @Column(name = "id_lubricante_ref")   private Long idLubricanteRef;

    @NotNull @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoNotificacion tipo;

    @NotBlank(message = "El mensaje es obligatorio")
    @Size(max = 500) @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
    private String mensaje;

    @Column(name = "leida", nullable = false)
    private Boolean leida = false;

    @Column(name = "fecha_generacion", nullable = false)
    private LocalDateTime fechaGeneracion;

    @Column(name = "destinatario_ref")
    private Long destinatarioRef;

    @Column(name = "destinatario_nombre", length = 100)
    private String destinatarioNombre;

    public enum TipoNotificacion { PROXIMIDAD, VENCIMIENTO, STOCK_BAJO }
}
