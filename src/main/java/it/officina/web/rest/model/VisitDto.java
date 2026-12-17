package it.officina.web.rest.model;

import java.time.OffsetDateTime;

public class VisitDto {
    private Long id;
    private Long vehicleId;
    private String plate;
    private OffsetDateTime enteredAt;
    private String status;
    private OffsetDateTime workStartedAt;
    private OffsetDateTime workFinishedAt;
    private OffsetDateTime withdrawnAt;

    public VisitDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public OffsetDateTime getEnteredAt() {
        return enteredAt;
    }

    public void setEnteredAt(OffsetDateTime enteredAt) {
        this.enteredAt = enteredAt;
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
