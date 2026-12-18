package it.officina.web.rest;

import it.officina.persistence.entity.Owner;
import it.officina.persistence.entity.Vehicle;
import it.officina.service.VehicleService;
import it.officina.web.rest.mapper.VehicleDTOMapper;
import it.officina.web.rest.model.PresenceCountResponse;
import it.officina.web.rest.model.VehicleDto;
import it.officina.web.rest.model.VehicleListResponse;
import it.officina.web.rest.model.VehicleRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.transaction.Transactional;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

import java.net.URI;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/api/vehicles")
@DenyAll
@Produces(MediaType.APPLICATION_JSON)
@SecurityScheme(securitySchemeName = "SecurityScheme", type = SecuritySchemeType.HTTP, scheme = "basic")
public class VehicleResource {
    private static final ZoneId ROME = ZoneId.of("Europe/Rome");

    private final VehicleService vehicleService;
    private final VehicleDTOMapper vehicleMapper;

    public VehicleResource(VehicleService vehicleService, VehicleDTOMapper vehicleMapper) {
        this.vehicleService = vehicleService;
        this.vehicleMapper = vehicleMapper;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"user", "moderator"})
    @SecurityRequirement(name = "SecurityScheme")
    @Operation(summary = "Crea un veicolo con i dati del proprietario")
    public Response create(@Valid VehicleRequest request) {
        Vehicle vehicle = vehicleService.createVehicle(
                request.getPlate(),
                request.getMake(),
                request.getModel(),
                toOwner(request));
        VehicleDto response = vehicleMapper.mapToDto(vehicle);

        return Response.created(URI.create("/api/vehicles/" + response.getPlate()))
                .entity(response)
                .build();
    }

    @PUT
    @Path("/{plate}")
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"user", "moderator"})
    @SecurityRequirement(name = "SecurityScheme")
    @Operation(summary = "Aggiorna i dati del veicolo e del proprietario")
    public VehicleDto update(@PathParam("plate") String plate, @Valid VehicleRequest request) {
        Vehicle vehicle = vehicleService.updateVehicle(
                plate,
                request.getPlate(),
                request.getMake(),
                request.getModel(),
                toOwner(request));
        return vehicleMapper.mapToDto(vehicle);
    }

    @GET
    @PermitAll
    @Operation(summary = "Elenca tutti i veicoli registrati")
    public VehicleListResponse findAll() {
        List<Vehicle> vehicles = vehicleService.findAllVehicles();
        return vehicleMapper.toVehicleListResponse(vehicles);
    }

    @GET
    @Path("/{plate}")
    @PermitAll
    @Operation(summary = "Cerca un veicolo tramite targa")
    public VehicleDto findByPlate(@PathParam("plate") String plate) {
        Vehicle vehicle = vehicleService.findVehicleByPlate(plate);
        return vehicleMapper.mapToDto(vehicle);
    }

    @GET
    @Path("/present")
    @PermitAll
    @Transactional
    @Operation(summary = "Elenca i veicoli presenti ora o in una data specifica")
    public VehicleListResponse findPresent(@QueryParam("date") String date) {
        return vehicleMapper.toVehiclePresenceListResponse(
                date == null
                        ? vehicleService.findVisitsPresentNow()
                        : vehicleService.findVisitsPresentOn(parseDate(date)));
    }

    @GET
    @Path("/present/count")
    @PermitAll
    @Transactional
    @Operation(summary = "Conta i veicoli presenti ora o in una data specifica")
    public PresenceCountResponse countPresent(@QueryParam("date") String date) {
        if (date == null) {
            LocalDate today = LocalDate.now(ROME);
            return vehicleMapper.toPresenceCountResponse(
                    today, vehicleService.findCurrentlyPresentVehicles().size());
        }

        LocalDate requestedDate = parseDate(date);
        return vehicleMapper.toPresenceCountResponse(
                requestedDate, vehicleService.countVehiclesPresentOn(requestedDate));
    }

    private LocalDate parseDate(String date) {
        try {
            return LocalDate.parse(date);
        } catch (DateTimeParseException exception) {
            throw new VehicleService.InvalidVehicleException(
                    "La data deve essere nel formato ISO YYYY-MM-DD.");
        }
    }

    private Owner toOwner(VehicleRequest request) {
        Owner owner = new Owner();
        owner.firstName = request.getOwner().getFirstName();
        owner.lastName = request.getOwner().getLastName();
        owner.phone = request.getOwner().getPhone();
        owner.email = request.getOwner().getEmail();
        return owner;
    }
}
