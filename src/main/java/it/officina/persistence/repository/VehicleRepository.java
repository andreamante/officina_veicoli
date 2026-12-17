package it.officina.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.officina.persistence.entity.Vehicle;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class VehicleRepository implements PanacheRepository<Vehicle> {
    public Optional<Vehicle> findByPlate(String plate) {
        return find("plate", plate).firstResultOptional();
    }
}
