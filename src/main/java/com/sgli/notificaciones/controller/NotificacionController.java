package com.sgli.notificaciones.controller;
import com.sgli.notificaciones.dto.*;
import com.sgli.notificaciones.entity.Notificacion;
import com.sgli.notificaciones.service.NotificacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Slf4j @RestController @RequestMapping("/api/notificaciones")
@Tag(name = "Notificaciones",
     description = "Genera y gestiona alertas del sistema: proximidad de vencimiento, vencimiento y stock bajo. " +
                   "Cada notificación tiene un destinatario y estado leída/no leída.")
public class NotificacionController {
    private final NotificacionService notificacionService;

    @Autowired
    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @Operation(summary = "Crear notificación",
               description = "Registra una nueva notificación dirigida a un destinatario.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Notificación creada exitosamente",
                     content = @Content(schema = @Schema(implementation = NotificacionResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping
    public ResponseEntity<NotificacionResponseDTO> crear(@Valid @RequestBody NotificacionRequestDTO dto) {
        log.info("POST /api/notificaciones tipo: {}", dto.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(notificacionService.crear(dto));
    }

    @Operation(summary = "Listar todas las notificaciones")
    @ApiResponse(responseCode = "200", description = "Lista retornada exitosamente")
    @GetMapping
    public ResponseEntity<List<NotificacionResponseDTO>> listarTodas() { return ResponseEntity.ok(notificacionService.listarTodas()); }

    @Operation(summary = "Obtener notificación por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificación encontrada",
                     content = @Content(schema = @Schema(implementation = NotificacionResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<NotificacionResponseDTO> obtenerPorId(
            @Parameter(description = "ID de la notificación", required = true, example = "1")
            @PathVariable Long id) { return ResponseEntity.ok(notificacionService.obtenerPorId(id)); }

    @Operation(summary = "Listar notificaciones por destinatario")
    @ApiResponse(responseCode = "200", description = "Lista de notificaciones del destinatario")
    @GetMapping("/destinatario/{destinatarioRef}")
    public ResponseEntity<List<NotificacionResponseDTO>> listarPorDestinatario(
            @Parameter(description = "ID del usuario destinatario", required = true, example = "1")
            @PathVariable Long destinatarioRef) { return ResponseEntity.ok(notificacionService.listarPorDestinatario(destinatarioRef)); }

    @Operation(summary = "Listar notificaciones no leídas por destinatario")
    @ApiResponse(responseCode = "200", description = "Lista de notificaciones no leídas")
    @GetMapping("/destinatario/{destinatarioRef}/no-leidas")
    public ResponseEntity<List<NotificacionResponseDTO>> listarNoLeidas(
            @Parameter(description = "ID del usuario destinatario", required = true, example = "1")
            @PathVariable Long destinatarioRef) { return ResponseEntity.ok(notificacionService.listarNoLeidasPorDestinatario(destinatarioRef)); }

    @Operation(summary = "Contar notificaciones no leídas",
               description = "Retorna el número de notificaciones no leídas de un destinatario (para badge de UI).")
    @ApiResponse(responseCode = "200", description = "Contador retornado, ej: {\"noLeidas\": 3}")
    @GetMapping("/destinatario/{destinatarioRef}/contador")
    public ResponseEntity<Map<String,Long>> contarNoLeidas(
            @Parameter(description = "ID del usuario destinatario", required = true, example = "1")
            @PathVariable Long destinatarioRef) { return ResponseEntity.ok(Map.of("noLeidas", notificacionService.contarNoLeidas(destinatarioRef))); }

    @Operation(summary = "Listar notificaciones por tipo",
               description = "Filtra por tipo: PROXIMIDAD, VENCIMIENTO o STOCK_BAJO.")
    @ApiResponse(responseCode = "200", description = "Lista de notificaciones del tipo indicado")
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<NotificacionResponseDTO>> listarPorTipo(
            @Parameter(description = "Tipo de notificación", required = true, example = "STOCK_BAJO")
            @PathVariable Notificacion.TipoNotificacion tipo) { return ResponseEntity.ok(notificacionService.listarPorTipo(tipo)); }

    @Operation(summary = "Marcar notificación como leída")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificación marcada como leída"),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @PatchMapping("/{id}/leer")
    public ResponseEntity<NotificacionResponseDTO> marcarComoLeida(
            @Parameter(description = "ID de la notificación", required = true, example = "1")
            @PathVariable Long id) { return ResponseEntity.ok(notificacionService.marcarComoLeida(id)); }

    @Operation(summary = "Marcar todas como leídas",
               description = "Marca como leídas todas las notificaciones de un destinatario.")
    @ApiResponse(responseCode = "200", description = "Notificaciones marcadas como leídas")
    @PatchMapping("/destinatario/{destinatarioRef}/leer-todas")
    public ResponseEntity<Void> marcarTodasComoLeidas(
            @Parameter(description = "ID del usuario destinatario", required = true, example = "1")
            @PathVariable Long destinatarioRef) { notificacionService.marcarTodasComoLeidas(destinatarioRef); return ResponseEntity.ok().build(); }

    @Operation(summary = "Eliminar notificación")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Notificación eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Notificación no encontrada")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID de la notificación a eliminar", required = true, example = "1")
            @PathVariable Long id) { notificacionService.eliminar(id); return ResponseEntity.noContent().build(); }
}
