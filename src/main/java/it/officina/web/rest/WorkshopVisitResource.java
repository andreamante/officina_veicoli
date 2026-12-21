package it.officina.web.rest;

import it.officina.persistence.entity.WorkshopVisit;
import it.officina.service.WorkshopVisitService;
import it.officina.web.rest.mapper.VehicleDTOMapper;
import it.officina.web.rest.model.VisitCreateRequest;
import it.officina.web.rest.model.VisitDto;
import it.officina.web.rest.model.VisitListResponse;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;

import java.net.URI;

@Path("/api/vehicles")
@DenyAll
@Produces(MediaType.APPLICATION_JSON)
public class WorkshopVisitResource {
    private final WorkshopVisitService visitService;
    private final VehicleDTOMapper vehicleMapper;

    public WorkshopVisitResource(WorkshopVisitService visitService, VehicleDTOMapper vehicleMapper) {
        this.visitService = visitService;
        this.vehicleMapper = vehicleMapper;
    }

    @POST
    @Path("/{plate}/visits")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"user", "moderator"})
    @SecurityRequirement(name = "SecurityScheme")
    @Transactional
    @Operation(summary = "Registra un nuovo ingresso del veicolo in officina")
    public Response registerVisit(
            @PathParam("plate") String plate,
            @Valid VisitCreateRequest request) {
        WorkshopVisit visit = visitService.registerVisit(plate, request.getEnteredAt());
        VisitDto response = vehicleMapper.mapToDto(visit);

        return Response.created(URI.create("/api/visits/" + response.getId()))
                .entity(response)
                .build();
    }

    @GET
    @Path("/{plate}/visits")
    @PermitAll
    @Transactional
    @Operation(summary = "Restituisce lo storico delle visite del veicolo")
    public VisitListResponse findHistory(@PathParam("plate") String plate) {
        return vehicleMapper.toVisitListResponse(visitService.findHistoryByPlate(plate));
    }
}
