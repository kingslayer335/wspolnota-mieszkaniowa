package org.example.commonwealth.entity.enums.issue;

import lombok.Getter;

@Getter
public enum IssueReplyStatus {
    SENT("Wysłane"),
    SEEN("Odczytane");
    private final String label;

    IssueReplyStatus(String label) {
        this.label = label;
    }

}