package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification {
    private Utilisateur destinataire;
    private String message;
    private LocalDateTime date;

    public Notification(Utilisateur destinataire, String message) {
        this.destinataire = destinataire;
        this.message = message;
        this.date = LocalDateTime.now();
    }

    public Utilisateur getDestinataire() { return destinataire; }
    public String getMessage() { return message; }
    public LocalDateTime getDate() { return date; }

    @Override
    public String toString() {
        return "[" + date.format(DateTimeFormatter.ofPattern("dd/MM HH:mm")) + "] " + message;
    }
}
