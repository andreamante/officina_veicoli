package it.officina.service;

import it.officina.persistence.entity.Owner;
import it.officina.persistence.entity.Vehicle;
import it.officina.persistence.entity.WorkshopVisit;
import it.officina.persistence.repository.OwnerRepository;
import it.officina.persistence.repository.VehicleRepository;
import it.officina.persistence.repository.WorkshopVisitRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@ApplicationScoped
public class VehicleService {
    private static final ZoneId ROME = ZoneId.of("Europe/Rome");

    private final VehicleRepository vehicles;
    private final OwnerRepository owners;
    private final WorkshopVisitRepository visits;

    public VehicleService(
            VehicleRepository vehicles,
            OwnerRepository owners,
            WorkshopVisitRepository visits) {
        this.vehicles = vehicles;
        this.owners = owners;
        this.visits = visits;
    }

    @Transactional
    public Vehicle createVehicle(String plate, String make, String model, Owner ownerDetails) {
        validateVehicleDetails(make, model, ownerDetails);
        String normalizedPlate = normalizePlate(plate);
        if (vehicles.findByPlate(normalizedPlate).isPresent()) {
            throw new VehicleConflictException(normalizedPlate);
        }

        Owner owner = new Owner();
        copyOwnerDetails(ownerDetails, owner);
        owners.persist(owner);

        Vehicle vehicle = new Vehicle();
        vehicle.plate = normalizedPlate;
        vehicle.make = make.trim();
        vehicle.model = model.trim();
        vehicle.owner = owner;
        vehicles.persist(vehicle);
        vehicles.flush();
        return vehicle;
    }

    @Transactional
    public Vehicle updateVehicle(
            String currentPlate,
            String newPlate,
            String make,
            String model,
            Owner ownerDetails) {
        validateVehicleDetails(make, model, ownerDetails);
        Vehicle vehicle = findVehicleByPlate(currentPlate);
        String normalizedPlate = normalizePlate(newPlate);
        vehicles.findByPlate(normalizedPlate)
                .filter(existing -> !existing.id.equals(vehicle.id))
                .ifPresent(existing -> {
                    throw new VehicleConflictException(normalizedPlate);
                });

        vehicle.plate = normalizedPlate;
        vehicle.make = make.trim();
        vehicle.model = model.trim();
        copyOwnerDetails(ownerDetails, vehicle.owner);
        vehicles.flush();
        return vehicle;
    }

    @Transactional
    public Vehicle findVehicleByPlate(String plate) {
        String normalizedPlate = normalizePlate(plate);
        return vehicles.findByPlateWithOwner(normalizedPlate)
                .orElseThrow(() -> new VehicleNotFoundException(normalizedPlate));
    }

    @Transactional
    public List<Vehicle> findAllVehicles() {
        return vehicles.listWithOwner();
    }

    @Transactional
    public List<Vehicle> findCurrentlyPresentVehicles() {
        return uniqueVehicles(findVisitsPresentNow());
    }

    @Transactional
    public List<WorkshopVisit> findVisitsPresentNow() {
        return visits.findPresentAt(OffsetDateTime.now(ROME));
    }

    @Transactional
    public List<Vehicle> findVehiclesPresentOn(LocalDate date) {
        return uniqueVehicles(findVisitsPresentOn(date));
    }

    @Transactional
    public List<WorkshopVisit> findVisitsPresentOn(LocalDate date) {
        if (date == null) {
            throw new InvalidVehicleException("La data richiesta è obbligatoria.");
        }

        OffsetDateTime dayStart = date.atStartOfDay(ROME).toOffsetDateTime();
        OffsetDateTime nextDayStart = date.plusDays(1).atStartOfDay(ROME).toOffsetDateTime();
        return visits.findPresentDuring(dayStart, nextDayStart);
    }

    @Transactional
    public List<Vehicle> findVehiclesPresentToday() {
        return findVehiclesPresentOn(LocalDate.now(ROME));
    }

    @Transactional
    public long countVehiclesPresentOn(LocalDate date) {
        return findVehiclesPresentOn(date).size();
    }

    private List<Vehicle> uniqueVehicles(List<WorkshopVisit> matchingVisits) {
        Map<Long, Vehicle> vehiclesById = new LinkedHashMap<>();
        for (WorkshopVisit visit : matchingVisits) {
            vehiclesById.putIfAbsent(visit.vehicle.id, visit.vehicle);
        }
        return vehiclesById.values().stream()
                .sorted((first, second) -> first.plate.compareTo(second.plate))
                .toList();
    }

    private void validateVehicleDetails(String make, String model, Owner ownerDetails) {
        requireText(make, "La marca è obbligatoria.");
        requireText(model, "Il modello è obbligatorio.");
        if (ownerDetails == null) {
            throw new InvalidVehicleException("I dati del proprietario sono obbligatori.");
        }
        requireText(ownerDetails.firstName, "Il nome del proprietario è obbligatorio.");
        requireText(ownerDetails.lastName, "Il cognome del proprietario è obbligatorio.");
        requireText(ownerDetails.phone, "Il telefono del proprietario è obbligatorio.");
        requireText(ownerDetails.email, "L'email del proprietario è obbligatoria.");
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidVehicleException(message);
        }
    }

    private void copyOwnerDetails(Owner source, Owner target) {
        target.firstName = source.firstName.trim();
        target.lastName = source.lastName.trim();
        target.phone = source.phone.trim();
        target.email = source.email.trim();
    }

    private String normalizePlate(String plate) {
        if (plate == null) {
            throw new InvalidVehicleException("La targa è obbligatoria.");
        }

        String normalizedPlate = plate.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        if (!normalizedPlate.matches("[A-Z0-9]{4,12}")) {
            throw new InvalidVehicleException("La targa deve contenere da 4 a 12 lettere o numeri.");
        }
        return normalizedPlate;
    }

    public static class InvalidVehicleException extends RuntimeException {
        public InvalidVehicleException(String message) {
            super(message);
        }
    }

    public static class VehicleNotFoundException extends RuntimeException {
        public VehicleNotFoundException(String plate) {
            super("Veicolo non trovato: " + plate);
        }
    }

    public static class VehicleConflictException extends RuntimeException {
        public VehicleConflictException(String plate) {
            super("Esiste già un veicolo con targa " + plate + ".");
        }
    }
}
