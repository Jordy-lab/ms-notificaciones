package com.sgli.notificaciones.service;

import com.sgli.notificaciones.dto.NotificacionRequestDTO;
import com.sgli.notificaciones.dto.NotificacionResponseDTO;
import com.sgli.notificaciones.entity.Notificacion;
import com.sgli.notificaciones.exception.RecursoNoEncontradoException;
import com.sgli.notificaciones.repository.NotificacionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificacionServiceImpl — suite completa")
class NotificacionServiceImplTest {

    @Mock private NotificacionRepository notificacionRepository;

    @InjectMocks
    private NotificacionServiceImpl service;

    private NotificacionRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new NotificacionRequestDTO();
        requestDTO.setTipo(Notificacion.TipoNotificacion.STOCK_BAJO);
        requestDTO.setMensaje("Stock bajo de Dry Lube F");
        requestDTO.setDestinatarioRef(1L);
        requestDTO.setDestinatarioNombre("Gustavo");
    }

    private Notificacion buildNotificacion(Long id, boolean leida) {
        return Notificacion.builder()
                .id(id)
                .tipo(Notificacion.TipoNotificacion.STOCK_BAJO)
                .mensaje("Stock bajo de Dry Lube F")
                .leida(leida)
                .destinatarioRef(1L)
                .destinatarioNombre("Gustavo")
                .build();
    }

    @Nested
    @DisplayName("crear()")
    class CrearTests {

        @Test
        @DisplayName("caso feliz — crea notificación con leida=false")
        void crear_exitoso() {
            when(notificacionRepository.save(any(Notificacion.class))).thenReturn(buildNotificacion(1L, false));
            NotificacionResponseDTO result = service.crear(requestDTO);
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getLeida()).isFalse();
            verify(notificacionRepository, times(1)).save(any(Notificacion.class));
        }
    }

    @Nested
    @DisplayName("obtenerPorId()")
    class ObtenerPorIdTests {

        @Test
        @DisplayName("retorna DTO cuando existe")
        void obtenerPorId_existe() {
            when(notificacionRepository.findById(1L)).thenReturn(Optional.of(buildNotificacion(1L, false)));
            assertThat(service.obtenerPorId(1L).getId()).isEqualTo(1L);
        }

        @Test
        @DisplayName("lanza RecursoNoEncontradoException cuando no existe")
        void obtenerPorId_noExiste() {
            when(notificacionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> service.obtenerPorId(99L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("listados")
    class ListadosTests {

        @Test
        @DisplayName("listarTodas retorna todas")
        void listarTodas() {
            when(notificacionRepository.findAll())
                    .thenReturn(List.of(buildNotificacion(1L, false), buildNotificacion(2L, true)));
            assertThat(service.listarTodas()).hasSize(2);
        }

        @Test
        @DisplayName("listarPorDestinatario filtra por destinatario")
        void listarPorDestinatario() {
            when(notificacionRepository.findByDestinatarioRef(1L))
                    .thenReturn(List.of(buildNotificacion(1L, false)));
            assertThat(service.listarPorDestinatario(1L)).hasSize(1);
        }

        @Test
        @DisplayName("listarNoLeidasPorDestinatario retorna solo no leídas")
        void listarNoLeidas() {
            when(notificacionRepository.findByDestinatarioRefAndLeida(1L, false))
                    .thenReturn(List.of(buildNotificacion(1L, false)));
            List<NotificacionResponseDTO> result = service.listarNoLeidasPorDestinatario(1L);
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getLeida()).isFalse();
        }

        @Test
        @DisplayName("listarPorTipo filtra por tipo")
        void listarPorTipo() {
            when(notificacionRepository.findByTipo(Notificacion.TipoNotificacion.STOCK_BAJO))
                    .thenReturn(List.of(buildNotificacion(1L, false)));
            assertThat(service.listarPorTipo(Notificacion.TipoNotificacion.STOCK_BAJO)).hasSize(1);
        }
    }

    @Nested
    @DisplayName("marcarComoLeida()")
    class MarcarLeidaTests {

        @Test
        @DisplayName("pone leida=true y guarda")
        void marcarComoLeida_exitoso() {
            Notificacion noLeida = buildNotificacion(1L, false);
            Notificacion leida = buildNotificacion(1L, true);
            when(notificacionRepository.findById(1L)).thenReturn(Optional.of(noLeida));
            when(notificacionRepository.save(any())).thenReturn(leida);
            NotificacionResponseDTO result = service.marcarComoLeida(1L);
            assertThat(result.getLeida()).isTrue();
            verify(notificacionRepository, times(1)).save(any());
        }

        @Test
        @DisplayName("lanza RecursoNoEncontradoException si no existe")
        void marcarComoLeida_noExiste() {
            when(notificacionRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> service.marcarComoLeida(99L))
                    .isInstanceOf(RecursoNoEncontradoException.class);
        }
    }

    @Nested
    @DisplayName("marcarTodasComoLeidas() / contarNoLeidas()")
    class MasivasTests {

        @Test
        @DisplayName("marca todas las pendientes como leídas")
        void marcarTodas_exitoso() {
            List<Notificacion> pendientes = List.of(buildNotificacion(1L, false), buildNotificacion(2L, false));
            when(notificacionRepository.findByDestinatarioRefAndLeida(1L, false)).thenReturn(pendientes);
            service.marcarTodasComoLeidas(1L);
            verify(notificacionRepository, times(1)).saveAll(anyList());
            assertThat(pendientes).allMatch(Notificacion::getLeida);
        }

        @Test
        @DisplayName("contarNoLeidas retorna el contador del repositorio")
        void contarNoLeidas_retornaContador() {
            when(notificacionRepository.countByDestinatarioRefAndLeidaFalse(1L)).thenReturn(3L);
            assertThat(service.contarNoLeidas(1L)).isEqualTo(3L);
        }
    }

    @Nested
    @DisplayName("eliminar()")
    class EliminarTests {

        @Test
        @DisplayName("elimina cuando el id existe")
        void eliminar_exitoso() {
            when(notificacionRepository.existsById(1L)).thenReturn(true);
            service.eliminar(1L);
            verify(notificacionRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("lanza RecursoNoEncontradoException si el id no existe")
        void eliminar_noExiste() {
            when(notificacionRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> service.eliminar(99L))
                    .isInstanceOf(RecursoNoEncontradoException.class)
                    .hasMessageContaining("99");
            verify(notificacionRepository, never()).deleteById(any());
        }
    }
}
