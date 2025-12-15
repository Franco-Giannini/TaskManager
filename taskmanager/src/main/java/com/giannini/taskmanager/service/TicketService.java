package com.giannini.taskmanager.service;

import com.giannini.taskmanager.domain.EstadoTarea;
import com.giannini.taskmanager.domain.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketService {

    //metodos crud basicos
    Ticket crearTicket(Ticket ticket);
    Optional<Ticket> buscarPorId(long id);
    Ticket actualizarTicket(Ticket ticket);
    List<Ticket> listarTodos();

    //metodos para el estado
    void actualizarEstado(Long id, EstadoTarea nuevoEstado);


    List<Ticket> buscarPorDevYEdo(String responsable, EstadoTarea estado);
    List<Object[]> generarReporteProductividad();


}
