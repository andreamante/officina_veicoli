package it.officina.web.rest.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.time.OffsetDateTime;

public class VisitUpdateRequest {
    @NotBlank
    @Pattern(regexp = "ARRIVATO|ACCETTATO|IN_LAVORAZIONE|PRONTO|RITIRATO")
    private String status;

    private OffsetDateTime workStartedAt;
    private OffsetDateTime workFinishedAt;
    private OffsetDateTime withdrawnAt;

    public VisitUpdateRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public OffsetDateTime getWorkStartedAt() {
        return workStartedAt;
    }

    public void setWorkStartedAt(OffsetDateTime workStartedAt) {
        this.workStartedAt = workStartedAt;
    }

    public OffsetDateTime getWorkFinishedAt() {
        return workFinishedAt;
    }

    public void setWorkFinishedAt(OffsetDateTime workFinishedAt) {
        this.workFinishedAt = workFinishedAt;
    }

    public OffsetDateTime getWithdrawnAt() {
        return withdrawnAt;
    }

    public void setWithdrawnAt(OffsetDateTime withdrawnAt) {
        this.withdrawnAt = withdrawnAt;
    }
}
