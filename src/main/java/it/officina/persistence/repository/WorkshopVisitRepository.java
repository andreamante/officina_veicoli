package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.officina.persistence.entity.WorkshopVisit;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class WorkshopVisitRepository implements PanacheRepository<WorkshopVisit> {
    public List<WorkshopVisit> findHistoryByVehicleId(Long vehicleId) {
        return list("vehicle.id = ?1 ORDER BY enteredAt DESC", vehicleId);
    }

    public Optional<WorkshopVisit> findOpenVisitByVehicleId(Long vehicleId) {
        return find("vehicle.id = ?1 AND withdrawnAt IS NULL ORDER BY enteredAt DESC", vehicleId)
                .firstResultOptional();
    }

    public boolean hasOpenVisitByVehicleId(Long vehicleId) {
        return count("vehicle.id = ?1 AND withdrawnAt IS NULL", vehicleId) > 0;
    }
}
