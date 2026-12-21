package it.officina.web.rest;

import it.officina.persistence.entity.WorkshopVisit;
import it.officina.service.WorkshopVisitService;
import it.officina.web.rest.mapper.VehicleDTOMapper;
import it.officina.web.rest.model.VisitDto;
import it.officina.web.rest.model.VisitUpdateRequest;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

@Path("/api/visits")
@DenyAll
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VisitResource {
    private final WorkshopVisitService visitService;
    private final VehicleDTOMapper vehicleMapper;

    public VisitResource(WorkshopVisitService visitService, VehicleDTOMapper vehicleMapper) {
        this.visitService = visitService;
        this.vehicleMapper = vehicleMapper;
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"user", "moderator"})
    @SecurityRequirement(name = "SecurityScheme")
    @Transactional
    @Operation(summary = "Aggiorna lo stato e le date di una visita")
    public VisitDto updateVisit(
            @PathParam("id") Long id,
            @Valid VisitUpdateRequest request) {
        WorkshopVisit visit = visitService.updateVisit(
                id,
                request.getStatus(),
                request.getWorkStartedAt(),
                request.getWorkFinishedAt(),
                request.getWithdrawnAt());
        return vehicleMapper.mapToDto(visit);
    }
}
