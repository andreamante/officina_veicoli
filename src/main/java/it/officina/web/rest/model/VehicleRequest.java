package it.officina.web.rest.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class VehicleRequest {
    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9 -]{4,12}")
    private String plate;

    @NotBlank
    @Size(max = 80)
    private String make;

    @NotBlank
    @Size(max = 100)
    private String model;

    @NotNull
    @Valid
    private OwnerRequest owner;

    public VehicleRequest() {
    }

    public String getPlate() {
        return plate;
    }

    public void setPlate(String plate) {
        this.plate = plate;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public OwnerRequest getOwner() {
        return owner;
    }

    public void setOwner(OwnerRequest owner) {
        this.owner = owner;
    }
}
