package com.giannini.taskmanager.service;

import com.giannini.taskmanager.domain.EstadoTarea;
import com.giannini.taskmanager.domain.Ticket;
import com.giannini.taskmanager.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.List;

@Service
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;

    // Inyección por Constructor
    @Autowired
    public TicketServiceImpl(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    // --- Implementación de Métodos ---

    @Override
    public Ticket crearTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    @Override
    public Optional<Ticket> buscarPorId(long id) {
        return ticketRepository.findById(id);
    }

    @Override
    public Ticket actualizarTicket(Ticket ticket) {
        return ticketRepository.save(ticket); // El save funciona como update si el ID existe
    }

    @Override
    public List<Ticket> listarTodos() {
        return ticketRepository.findAll();
    }

    @Override
    public void actualizarEstado(Long id, EstadoTarea nuevoEstado) {
        Optional<Ticket> optionalTicket = ticketRepository.findById(id);

        if (optionalTicket.isEmpty()) {
            throw new RuntimeException("Ticket no encontrado con ID: " + id);
        }

        Ticket ticket = optionalTicket.get();

        ticket.setEstado(nuevoEstado);
        ticketRepository.save(ticket);
    }

    @Override
    public List<Ticket> buscarPorDevYEdo(String responsable, EstadoTarea estado) {
        return ticketRepository.findByEstadoAndResponsable(estado, responsable);
    }

    @Override
    public List<Object[]> generarReporteProductividad() {
        return ticketRepository.countFinalizedTicketsByResponsable();
    }
}
