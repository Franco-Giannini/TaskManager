package com.giannini.taskmanager.console;

import com.giannini.taskmanager.domain.EstadoTarea;
import com.giannini.taskmanager.domain.Ticket;
import com.giannini.taskmanager.repository.TicketRepository;
import com.giannini.taskmanager.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component//para que spring lo ejecute al iniciar
public class MenuRunner implements CommandLineRunner {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketService ticketService;

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        boolean ejecutando = true;

        while (ejecutando){
            System.out.println("\n--- GESTION DE TICKETS IT ---");
            System.out.println("1. Crear un nuevo Ticket");
            System.out.println("2. Ver todos los Tickets");
            System.out.println("3. Buscar Tickets por Estado");
            System.out.println("4. Actualizar Estado de un Ticket");
            System.out.println("5. Buscar Tickets por Dev y Estado");
            System.out.println("6. Reporte de Productividad (finalizados)");
            System.out.println("7. Salir");
            System.out.println("Elija una opcion");

            int opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion){
                case 1:
                    crearTicket(scanner);
                    break;
                case 2:
                    listarTickets();
                    break;
                case 3:
                    buscarPorEstado(scanner);
                    break;
                case 4:
                    actualizarEstado(scanner);
                    break;
                case 5:
                    buscarPorDevYEdo(scanner);
                    break;
                case 6:
                    generarReporteProductividad();
                    break;
                case 7:
                    ejecutando = false;
                    System.out.println("Cerrando sistema...");
                    break;
                default:
                    System.out.println("Opción no válida.");

            }
        }
    }

    private void crearTicket(Scanner scanner) {
        System.out.println("\n--- NUEVO TICKET ---");

        // Pide datos
        System.out.print("Título: ");
        String titulo = scanner.nextLine();
        System.out.print("Descripción: ");
        String desc = scanner.nextLine();
        System.out.print("Responsable: ");
        String dev = scanner.nextLine();

        EstadoTarea estado = seleccionarEstado(scanner);

        Ticket nuevoTicket = new Ticket();
        nuevoTicket.setTitulo(titulo);
        nuevoTicket.setDescription(desc);
        nuevoTicket.setResponsable(dev);
        nuevoTicket.setEstado(estado);

        try {
            //envia el ticket y el id del proyecto al servicio
            ticketService.crearTicket(nuevoTicket);
            System.out.println("Ticket guardado y vinculado al proyecto.");
        } catch (Exception e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private void listarTickets() {
        List<Ticket> tickets = ticketRepository.findAll();
        if (tickets.isEmpty()){
            System.out.println("No hay tickets registrados.");
        }else {
            System.out.println("\n--- LISTA DE TICKETS ---");
            for (Ticket t : tickets) {
                System.out.println(t.getId() + " | " + t.getTitulo() + " | " + t.getEstado() + " | " + t.getResponsable());
            }
        }
    }

    private void buscarPorEstado(Scanner scanner) {
        System.out.println("¿Que estado busca?");
        EstadoTarea estado = seleccionarEstado(scanner);

        List<Ticket> tickets = ticketRepository.findByEstado(estado);
        System.out.println("--- Tickets en " + estado + " ---");
        tickets.forEach(t -> System.out.println("ID:" + t.getId() + " - " + t.getTitulo()));
    }

    private void actualizarEstado(Scanner scanner) {
        listarTickets();
        System.out.print("Ingrese el ID del Ticket a actualizar: ");
        Long id = scanner.nextLong();
        scanner.nextLine();

        Ticket ticket = ticketRepository.findById(id).orElse(null);
        if (ticket == null) {
            System.out.println(" Ticket no encontrado.");
            return;
        }

        System.out.println("Ticket seleccionado: " + ticket.getTitulo());
        System.out.println("Estado actual: " + ticket.getEstado());

        System.out.println("Seleccione nuevo estado:");
        EstadoTarea nuevoEstado = seleccionarEstado(scanner);

        ticket.setEstado(nuevoEstado);
        ticketRepository.save(ticket); // El save funciona como Update si el ID ya existe
        System.out.println("✅ Estado actualizado correctamente.");
    }

    private void buscarPorDevYEdo(Scanner scanner) {
        System.out.println("\n--- BÚSQUEDA AVANZADA ---");
        System.out.print("Ingrese el nombre del Desarrollador: ");
        String responsable = scanner.nextLine();

        System.out.println("Seleccione el Estado de los tickets:");
        EstadoTarea estado = seleccionarEstado(scanner);

        List<Ticket> tickets = ticketRepository.findByEstadoAndResponsable(estado, responsable);

        if (tickets.isEmpty()) {
            System.out.println(" No se encontraron tickets para " + responsable + " en estado " + estado);
        } else {
            System.out.println("--- Tickets de " + responsable + " en estado " + estado + " ---");
            tickets.forEach(t -> System.out.println("ID: " + t.getId() + " | Título: " + t.getTitulo()));
        }
    }

    private void generarReporteProductividad() {
        System.out.println("\n--- REPORTE DE PRODUCTIVIDAD ---");
        // Llama metodo JPQL retorna List<Object[]>
        List<Object[]> reportes = ticketRepository.countFinalizedTicketsByResponsable();

        if (reportes.isEmpty()) {
            System.out.println("No hay tickets FINALIZADA para reportar.");
            return;
        }

        System.out.println("---------------------------------");
        System.out.printf("| %-20s | %-5s |%n", "Responsable", "Total Finalizados");
        System.out.println("---------------------------------");

        for (Object[] resultado : reportes) {
            String responsable = (String) resultado[0]; // El nombre del responsable
            Long conteo = (Long) resultado[1];       // El conteo de tickets

            System.out.printf("| %-20s | %-5d |%n", responsable, conteo);
        }
        System.out.println("---------------------------------");
    }

    // Metodo para elegir el ENUM
    private EstadoTarea seleccionarEstado(Scanner scanner) {
        System.out.println("Seleccione estado:");
        System.out.println("1. PENDIENTE");
        System.out.println("2. EN_PROGRESO");
        System.out.println("3. CODE_REVIEW");
        System.out.println("4. FINALIZADA");
        System.out.print("Opción: ");

        int opcion = scanner.nextInt();
        scanner.nextLine();

        switch (opcion) {
            case 1: return EstadoTarea.PENDIENTE;
            case 2: return EstadoTarea.EN_PROGRESO;
            case 3: return EstadoTarea.CODE_REVIEW;
            case 4: return EstadoTarea.FINALIZADA;
            default:
                System.out.println("Opción inválida, asignando PENDIENTE por defecto." + opcion);
                return EstadoTarea.PENDIENTE;
        }
    }
}
