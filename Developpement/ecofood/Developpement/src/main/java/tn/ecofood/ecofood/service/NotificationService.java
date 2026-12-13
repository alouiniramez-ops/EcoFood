package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

import java.util.ArrayList;

public class NotificationService {
    private ArrayList<Notification> notifications = new ArrayList<Notification>();

    public void notifier(Utilisateur destinataire, String message) {
        notifications.add(new Notification(destinataire, message));
    }

    public ArrayList<String> getNotifications(Utilisateur u) {
        ArrayList<String> resultat = new ArrayList<String>();
        for (int i = notifications.size() - 1; i >= 0; i--) {
            if (notifications.get(i).getDestinataire() == u) {
                resultat.add(notifications.get(i).toString());
            }
        }
        return resultat;
    }
}
