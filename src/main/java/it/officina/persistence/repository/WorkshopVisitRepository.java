package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.officina.persistence.entity.WorkshopVisit;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class WorkshopVisitRepository implements PanacheRepository<WorkshopVisit> {
    public List<WorkshopVisit> findPresentAt(OffsetDateTime instant) {
        return list(
                "enteredAt <= ?1 AND (withdrawnAt IS NULL OR withdrawnAt > ?1) ORDER BY enteredAt",
                instant);
    }

    public List<WorkshopVisit> findPresentDuring(OffsetDateTime dayStart, OffsetDateTime nextDayStart) {
        return list(
                "enteredAt < ?1 AND (withdrawnAt IS NULL OR withdrawnAt > ?2) ORDER BY enteredAt",
                nextDayStart,
                dayStart);
    }

    public List<WorkshopVisit> findHistoryByVehicleId(Long vehicleId) {
        return list("vehicle.id = ?1 ORDER BY enteredAt DESC", vehicleId);
    }

    public Optional<WorkshopVisit> findOpenVisitByVehicleId(Long vehicleId) {
        return find("vehicle.id = ?1 AND withdrawnAt IS NULL ORDER BY enteredAt DESC", vehicleId)
                .firstResultOptional();
    }

    public Optional<WorkshopVisit> findByIdWithVehicleAndOwner(Long visitId) {
        return find(
                "select visit from WorkshopVisit visit "
                        + "join fetch visit.vehicle vehicle "
                        + "join fetch vehicle.owner "
                        + "where visit.id = ?1",
                visitId).firstResultOptional();
    }

    public boolean hasOpenVisitByVehicleId(Long vehicleId) {
        return count("vehicle.id = ?1 AND withdrawnAt IS NULL", vehicleId) > 0;
    }
}
