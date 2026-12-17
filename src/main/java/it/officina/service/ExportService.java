package it.officina.service;

import it.officina.persistence.entity.Owner;
import it.officina.persistence.entity.Vehicle;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@ApplicationScoped
public class ExportService {
    private static final String[] HEADERS = {
            "Targa", "Marca", "Modello", "Nome", "Cognome", "Telefono", "Email"
    };

    private final VehicleService vehicleService;

    public ExportService(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @Transactional
    public byte[] exportTodayCsv() {
        List<Vehicle> vehicles = vehicleService.findVehiclesPresentToday();
        StringBuilder csv = new StringBuilder("\uFEFF");
        appendCsvRow(csv, HEADERS);

        for (Vehicle vehicle : vehicles) {
            Owner owner = vehicle.owner;
            appendCsvRow(csv, new String[]{
                    vehicle.plate,
                    vehicle.make,
                    vehicle.model,
                    owner.firstName,
                    owner.lastName,
                    owner.phone,
                    owner.email
            });
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional
    public byte[] exportTodayXlsx() throws IOException {
        List<Vehicle> vehicles = vehicleService.findVehiclesPresentToday();
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Veicoli presenti oggi");
            writeRow(sheet.createRow(0), HEADERS);

            int rowNumber = 1;
            for (Vehicle vehicle : vehicles) {
                Owner owner = vehicle.owner;
                writeRow(sheet.createRow(rowNumber++), new String[]{
                        vehicle.plate,
                        vehicle.make,
                        vehicle.model,
                        owner.firstName,
                        owner.lastName,
                        owner.phone,
                        owner.email
                });
            }

            for (int column = 0; column < HEADERS.length; column++) {
                sheet.autoSizeColumn(column);
            }

            workbook.write(output);
            return output.toByteArray();
        }
    }

    private void appendCsvRow(StringBuilder csv, String[] values) {
        for (int column = 0; column < values.length; column++) {
            if (column > 0) {
                csv.append(',');
            }
            csv.append(escapeCsv(values[column]));
        }
        csv.append("\r\n");
    }

    private String escapeCsv(String value) {
        String safeValue = value == null ? "" : value;
        return "\"" + safeValue.replace("\"", "\"\"") + "\"";
    }

    private void writeRow(Row row, String[] values) {
        for (int column = 0; column < values.length; column++) {
            row.createCell(column).setCellValue(values[column] == null ? "" : values[column]);
        }
    }
}
