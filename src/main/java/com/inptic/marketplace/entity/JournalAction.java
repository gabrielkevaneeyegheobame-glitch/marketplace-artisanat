package com.inptic.marketplace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Journalisation (exigence S8) : qui a fait quoi, et quand. */
@Entity
@Table(name = "journal_action")
@Getter @Setter
public class JournalAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String utilisateur;

    @Column(length = 500)
    private String action;

    @Column(name = "date_action")
    private LocalDateTime dateAction = LocalDateTime.now();
}
