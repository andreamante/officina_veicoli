package it.officina.web.rest.model;

import java.util.List;

public class VisitListResponse {
    private List<VisitDto> visits;

    public VisitListResponse() {
    }

    public VisitListResponse(List<VisitDto> visits) {
        this.visits = visits;
    }

    public List<VisitDto> getVisits() {
        return visits;
    }

    public void setVisits(List<VisitDto> visits) {
        this.visits = visits;
    }
}
