package com.giannini.taskmanager.repository;

import com.giannini.taskmanager.domain.Ticket;
import com.giannini.taskmanager.domain.EstadoTarea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long>{
    List<Ticket> findByEstado(EstadoTarea estado);
    List<Ticket> findByEstadoAndResponsable(EstadoTarea estado, String responsable);

    @Query("SELECT t.responsable, COUNT(t) " +//selecciona el nombre del dev y conteo de tickets
        "FROM Ticket t " +
        "WHERE t.estado = com.giannini.taskmanager.domain.EstadoTarea.FINALIZADA " +//filtra solo por tickets terminados
        "GROUP BY t.responsable")//agrupa resultados para sumar los tickets por cada nombre del dev
    List<Object[]> countFinalizedTicketsByResponsable();
}
