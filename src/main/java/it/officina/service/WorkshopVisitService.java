package it.officina.service;

import it.officina.persistence.entity.Vehicle;
import it.officina.persistence.entity.VisitStatus;
import it.officina.persistence.entity.WorkshopVisit;
import it.officina.persistence.repository.VehicleRepository;
import it.officina.persistence.repository.WorkshopVisitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;

@ApplicationScoped
public class WorkshopVisitService {
    private final VehicleRepository vehicles;
    private final WorkshopVisitRepository visits;

    public WorkshopVisitService(VehicleRepository vehicles, WorkshopVisitRepository visits) {
        this.vehicles = vehicles;
        this.visits = visits;
    }

    @Transactional
    public WorkshopVisit registerVisit(String plate, OffsetDateTime enteredAt) {
        if (enteredAt == null) {
            throw new InvalidVisitException("La data e l'ora di ingresso sono obbligatorie.");
        }

        String normalizedPlate = normalizePlate(plate);
        Vehicle vehicle = vehicles.findByPlate(normalizedPlate)
                .orElseThrow(() -> new VehicleNotFoundException(normalizedPlate));

        if (visits.hasOpenVisitByVehicleId(vehicle.id)) {
            throw new OpenVisitConflictException(vehicle.plate);
        }

        WorkshopVisit visit = new WorkshopVisit();
        visit.vehicle = vehicle;
        visit.enteredAt = enteredAt;
        visit.status = VisitStatus.ARRIVATO;

        visits.persist(visit);
        visits.flush();
        return visit;
    }

    @Transactional
    public WorkshopVisit updateVisit(
            Long visitId,
            String requestedStatus,
            OffsetDateTime workStartedAt,
            OffsetDateTime workFinishedAt,
            OffsetDateTime withdrawnAt) {
        if (visitId == null) {
            throw new VisitNotFoundException(null);
        }

        WorkshopVisit visit = visits.findByIdWithVehicleAndOwner(visitId)
                .orElseThrow(() -> new VisitNotFoundException(visitId));
        VisitStatus newStatus = parseStatus(requestedStatus);
        validateTransition(visit.status, newStatus);
        validateDates(visit, newStatus, workStartedAt, workFinishedAt, withdrawnAt);

        visit.status = newStatus;
        visit.workStartedAt = workStartedAt;
        visit.workFinishedAt = workFinishedAt;
        visit.withdrawnAt = withdrawnAt;

        visits.flush();
        return visit;
    }

    @Transactional
    public List<WorkshopVisit> findHistoryByPlate(String plate) {
        Vehicle vehicle = findVehicle(plate);
        return visits.findHistoryByVehicleId(vehicle.id);
    }

    @Transactional
    public WorkshopVisit findOpenVisitByPlate(String plate) {
        Vehicle vehicle = findVehicle(plate);
        return visits.findOpenVisitByVehicleId(vehicle.id).orElse(null);
    }

    private Vehicle findVehicle(String plate) {
        String normalizedPlate = normalizePlate(plate);
        return vehicles.findByPlate(normalizedPlate)
                .orElseThrow(() -> new VehicleNotFoundException(normalizedPlate));
    }

    private String normalizePlate(String plate) {
        if (plate == null) {
            throw new InvalidVisitException("La targa è obbligatoria.");
        }

        String normalized = plate.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z0-9]{4,12}")) {
            throw new InvalidVisitException("La targa deve contenere da 4 a 12 lettere o numeri.");
        }
        return normalized;
    }

    private VisitStatus parseStatus(String value) {
        if (value == null) {
            throw new InvalidVisitException("Lo stato della visita è obbligatorio.");
        }

        try {
            return VisitStatus.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new InvalidVisitException("Lo stato della visita non è ammesso.");
        }
    }

    private void validateTransition(VisitStatus current, VisitStatus requested) {
        if (current == null || requested.ordinal() < current.ordinal()
                || requested.ordinal() > current.ordinal() + 1) {
            throw new InvalidVisitException(
                    "Sono consentiti solo lo stato corrente o quello immediatamente successivo.");
        }
    }

    private void validateDates(
            WorkshopVisit visit,
            VisitStatus status,
            OffsetDateTime workStartedAt,
            OffsetDateTime workFinishedAt,
            OffsetDateTime withdrawnAt) {
        if (workStartedAt != null && workStartedAt.isBefore(visit.enteredAt)) {
            throw new InvalidVisitException("L'inizio lavorazione non può precedere l'ingresso.");
        }
        if (workFinishedAt != null
                && (workStartedAt == null || workFinishedAt.isBefore(workStartedAt))) {
            throw new InvalidVisitException(
                    "La fine lavorazione richiede l'inizio e non può precederlo.");
        }
        if (withdrawnAt != null
                && (workFinishedAt == null || withdrawnAt.isBefore(workFinishedAt))) {
            throw new InvalidVisitException(
                    "Il ritiro richiede la fine lavorazione e non può precederla.");
        }

        if ((status == VisitStatus.IN_LAVORAZIONE || status == VisitStatus.PRONTO
                || status == VisitStatus.RITIRATO) && workStartedAt == null) {
            throw new InvalidVisitException(
                    "Lo stato richiesto richiede la data di inizio lavorazione.");
        }
        if ((status == VisitStatus.PRONTO || status == VisitStatus.RITIRATO)
                && workFinishedAt == null) {
            throw new InvalidVisitException(
                    "Lo stato richiesto richiede la data di fine lavorazione.");
        }
        if ((status == VisitStatus.ARRIVATO || status == VisitStatus.ACCETTATO)
                && (workStartedAt != null || workFinishedAt != null)) {
            throw new InvalidVisitException(
                    "Le date di lavorazione non sono ammesse prima dello stato IN_LAVORAZIONE.");
        }
        if (status == VisitStatus.IN_LAVORAZIONE && workFinishedAt != null) {
            throw new InvalidVisitException(
                    "La fine lavorazione è ammessa solo nello stato PRONTO o RITIRATO.");
        }
        if ((status == VisitStatus.RITIRATO) != (withdrawnAt != null)) {
            throw new InvalidVisitException(
                    "Lo stato RITIRATO richiede la data di ritiro e gli altri stati non la ammettono.");
        }
    }

    public static class InvalidVisitException extends RuntimeException {
        public InvalidVisitException(String message) {
            super(message);
        }
    }

    public static class VehicleNotFoundException extends RuntimeException {
        public VehicleNotFoundException(String plate) {
            super("Veicolo non trovato: " + plate);
        }
    }

    public static class VisitNotFoundException extends RuntimeException {
        public VisitNotFoundException(Long visitId) {
            super(visitId == null ? "Identificativo visita obbligatorio."
                    : "Visita non trovata: " + visitId);
        }
    }

    public static class OpenVisitConflictException extends RuntimeException {
        public OpenVisitConflictException(String plate) {
            super("Il veicolo " + plate + " ha già una visita non ritirata.");
        }
    }
}
