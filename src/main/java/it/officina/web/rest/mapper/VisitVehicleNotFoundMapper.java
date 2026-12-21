package it.officina.web.rest.mapper;

import it.officina.service.WorkshopVisitService;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class VisitVehicleNotFoundMapper
        implements ExceptionMapper<WorkshopVisitService.VehicleNotFoundException> {
    @Override
    public Response toResponse(WorkshopVisitService.VehicleNotFoundException exception) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("status", Response.Status.NOT_FOUND.getStatusCode(),
                        "message", exception.getMessage()))
                .build();
    }
}
