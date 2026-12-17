package it.officina.web.rest.model;

import java.util.List;

public class VehicleListResponse {
    private List<VehicleDto> vehicles;

    public VehicleListResponse() {
    }

    public VehicleListResponse(List<VehicleDto> vehicles) {
        this.vehicles = vehicles;
    }

    public List<VehicleDto> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<VehicleDto> vehicles) {
        this.vehicles = vehicles;
    }
}
