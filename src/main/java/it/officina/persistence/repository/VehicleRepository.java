package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.officina.persistence.entity.Vehicle;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class VehicleRepository implements PanacheRepository<Vehicle> {
    public Optional<Vehicle> findByPlate(String plate) {
        return find("plate", plate).firstResultOptional();
    }

    public Optional<Vehicle> findByPlateWithOwner(String plate) {
        return find(
                "select vehicle from Vehicle vehicle join fetch vehicle.owner where vehicle.plate = ?1",
                plate).firstResultOptional();
    }

    public List<Vehicle> listWithOwner() {
        return find(
                "select vehicle from Vehicle vehicle join fetch vehicle.owner order by vehicle.plate")
                .list();
    }
}
