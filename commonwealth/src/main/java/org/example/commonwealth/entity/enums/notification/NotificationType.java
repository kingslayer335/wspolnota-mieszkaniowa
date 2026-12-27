package org.example.commonwealth.entity.enums.notification;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum NotificationType {
    USER_PASSWORD_CHANGE("Twoje hasło zostało zmienione"),
    USER_PROFILE_UPDATE("Twój profil został zaktualizowany"),

    ISSUE_CREATE("Stworzyłeś nowe zgłoszenie"),
    ISSUE_CREATE_ADMIN("Użytkownik stworzył nowe zgłoszenie"),
    ISSUE_STATUS_CHANGE("Status zgłoszenia został zmieniony"),
    ISSUE_STATUS_CLOSED("Twoje zgłoszenie zostało zamknięte"),
    ISSUE_REPLY("Dodano nowy komentarz do zgłoszenia"),

    APARTMENT_UPDATE("Twoje mieszkanie zostało zaktualizowane"),
    APARTMENT_OWNER_ASSIGNMENT("Zostałeś przypisany jako własciciel mieszkania"),

    DOCUMENT_CREATE("Masz nowy dokument"),
    DOCUMENT_UPDATE("Twój dokument został zaktualizowany"),
    DOCUMENT_DELETE("Twój dokument został usunięty"),
    PAYMENT_CREATE("Masz nową płatność"),
    PAYMENT_REPORTED_ADMIN("Użytkownik zgłosił wpłatę"),
    PAYMENT_STATUS_CHANGE("Status płatności został zmieniony"),
    // w bazie zapisuje się numer typu, więc nowe dopisujemy na końcu
    ISSUE_ANNOUNCEMENT("Nowe ogłoszenie od administracji");

    private final String label;

}