package org.example.commonwealth.entity.enums.issue;

import lombok.Getter;

@Getter
public enum IssueStatus {
    NEW("Nowe"),
    IN_PROGRESS("W realizacji"),
    CLOSED("Zamknięte");

    private final String label;

    IssueStatus(String label) {
        this.label = label;
    }


}