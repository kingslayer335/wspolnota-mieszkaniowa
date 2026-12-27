package org.example.commonwealth.entity.enums.issue;

import lombok.Getter;

@Getter
public enum IssueCategory {
    APARTMENT("Mieszkanie"),
    DOCUMENT("Dokumenty i umowy"),
    PAYMENT("Rozliczenia i płatności"),
    OTHER("Inne"),
    ANNOUNCEMENT("Ogłoszenie");

    private final String label;

    IssueCategory(String label) {
        this.label = label;
    }

}