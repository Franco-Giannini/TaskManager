package com.giannini.taskmanager.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tickets")

public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String responsable;

    @Enumerated(EnumType.STRING)
    private EstadoTarea estado;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Ticket(String titulo, String description, String responsable, EstadoTarea estado){
        this.titulo = titulo;
        this.description = description;
        this.responsable = responsable;
        this.estado = estado;
    }

}
