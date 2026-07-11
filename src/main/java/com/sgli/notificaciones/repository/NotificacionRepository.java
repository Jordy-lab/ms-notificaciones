package com.sgli.notificaciones.repository;
import com.sgli.notificaciones.entity.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
    List<Notificacion> findByDestinatarioRef(Long destinatarioRef);
    List<Notificacion> findByDestinatarioRefAndLeida(Long destinatarioRef, Boolean leida);
    List<Notificacion> findByTipo(Notificacion.TipoNotificacion tipo);
    List<Notificacion> findByLeida(Boolean leida);
    long countByDestinatarioRefAndLeidaFalse(Long destinatarioRef);
}
