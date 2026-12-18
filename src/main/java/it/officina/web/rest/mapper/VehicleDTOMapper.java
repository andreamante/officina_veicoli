package it.officina.web.rest.mapper;

import it.officina.persistence.entity.Owner;
import it.officina.persistence.entity.Vehicle;
import it.officina.persistence.entity.WorkshopVisit;
import it.officina.web.rest.model.OwnerDto;
import it.officina.web.rest.model.PresenceCountResponse;
import it.officina.web.rest.model.VehicleDto;
import it.officina.web.rest.model.VehicleListResponse;
import it.officina.web.rest.model.VisitDto;
import it.officina.web.rest.model.VisitListResponse;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class VehicleDTOMapper {
    public OwnerDto mapToDto(Owner owner) {
        if (owner == null) {
            return null;
        }

        OwnerDto dto = new OwnerDto();
        dto.setId(owner.id);
        dto.setFirstName(owner.firstName);
        dto.setLastName(owner.lastName);
        dto.setPhone(owner.phone);
        dto.setEmail(owner.email);
        return dto;
    }

    public VehicleDto mapToDto(Vehicle vehicle) {
        if (vehicle == null) {
            return null;
        }

        VehicleDto dto = new VehicleDto();
        dto.setId(vehicle.id);
        dto.setPlate(vehicle.plate);
        dto.setMake(vehicle.make);
        dto.setModel(vehicle.model);
        dto.setOwner(mapToDto(vehicle.owner));
        dto.setVisits(List.of());
        return dto;
    }

    public VisitDto mapToDto(WorkshopVisit visit) {
        if (visit == null) {
            return null;
        }

        VisitDto dto = new VisitDto();
        dto.setId(visit.id);
        dto.setEnteredAt(visit.enteredAt);
        dto.setStatus(visit.status == null ? null : visit.status.name());
        dto.setWorkStartedAt(visit.workStartedAt);
        dto.setWorkFinishedAt(visit.workFinishedAt);
        dto.setWithdrawnAt(visit.withdrawnAt);

        if (visit.vehicle != null) {
            dto.setVehicleId(visit.vehicle.id);
            dto.setPlate(visit.vehicle.plate);
        }

        return dto;
    }

    public List<VehicleDto> mapVehiclesToDto(List<Vehicle> vehicles) {
        if (vehicles == null) {
            return List.of();
        }
        return vehicles.stream().map(this::mapToDto).toList();
    }

    public List<VisitDto> mapVisitsToDto(List<WorkshopVisit> visits) {
        if (visits == null) {
            return List.of();
        }
        return visits.stream().map(this::mapToDto).toList();
    }

    public VehicleListResponse toVehicleListResponse(List<Vehicle> vehicles) {
        return new VehicleListResponse(mapVehiclesToDto(vehicles));
    }

    public VehicleListResponse toVehiclePresenceListResponse(List<WorkshopVisit> visits) {
        Map<Long, VehicleDto> vehiclesById = new LinkedHashMap<>();
        if (visits != null) {
            for (WorkshopVisit visit : visits) {
                if (visit == null || visit.vehicle == null) {
                    continue;
                }

                VehicleDto vehicleDto = vehiclesById.computeIfAbsent(
                        visit.vehicle.id,
                        ignored -> {
                            VehicleDto dto = mapToDto(visit.vehicle);
                            dto.setVisits(new ArrayList<>());
                            return dto;
                        });
                vehicleDto.getVisits().add(mapToDto(visit));
            }
        }

        List<VehicleDto> vehicles = vehiclesById.values().stream()
                .sorted(Comparator.comparing(VehicleDto::getPlate))
                .toList();
        return new VehicleListResponse(vehicles);
    }

    public VisitListResponse toVisitListResponse(List<WorkshopVisit> visits) {
        return new VisitListResponse(mapVisitsToDto(visits));
    }

    public PresenceCountResponse toPresenceCountResponse(LocalDate date, long count) {
        return new PresenceCountResponse(date, count);
    }
}
