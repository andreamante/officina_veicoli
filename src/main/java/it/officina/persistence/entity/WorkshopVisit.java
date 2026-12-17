package it.officina.persistence.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "workshop_visits")
public class WorkshopVisit extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    public Vehicle vehicle;

    @Column(name = "entered_at", nullable = false)
    public OffsetDateTime enteredAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    public VisitStatus status;

    @Column(name = "work_started_at")
    public OffsetDateTime workStartedAt;

    @Column(name = "work_finished_at")
    public OffsetDateTime workFinishedAt;

    @Column(name = "withdrawn_at")
    public OffsetDateTime withdrawnAt;
}
