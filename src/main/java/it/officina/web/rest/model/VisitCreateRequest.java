package it.officina.web.rest.model;

import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public class VisitCreateRequest {
    @NotNull
    private OffsetDateTime enteredAt;

    public VisitCreateRequest() {
    }

    public OffsetDateTime getEnteredAt() {
        return enteredAt;
    }

    public void setEnteredAt(OffsetDateTime enteredAt) {
        this.enteredAt = enteredAt;
    }
}
