package it.officina.web.rest;

import it.officina.service.ExportService;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;

import java.io.IOException;

@Path("/api/exports/vehicles")
@DenyAll
public class ExportResource {
    private static final String XLSX_MEDIA_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ExportService exportService;

    public ExportResource(ExportService exportService) {
        this.exportService = exportService;
    }

    @GET
    @Path("/today.csv")
    @PermitAll
    @Produces("text/csv")
    @Operation(summary = "Scarica in CSV i veicoli presenti oggi")
    public Response exportTodayCsv() {
        return Response.ok(exportService.exportTodayCsv(), "text/csv; charset=UTF-8")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"veicoli-oggi.csv\"")
                .build();
    }

    @GET
    @Path("/today.xlsx")
    @PermitAll
    @Produces(XLSX_MEDIA_TYPE)
    @Operation(summary = "Scarica in Excel i veicoli presenti oggi")
    public Response exportTodayXlsx() throws IOException {
        return Response.ok(exportService.exportTodayXlsx(), XLSX_MEDIA_TYPE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"veicoli-oggi.xlsx\"")
                .build();
    }
}
