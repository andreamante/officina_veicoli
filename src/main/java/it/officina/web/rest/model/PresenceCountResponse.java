package it.officina.web.rest.model;

import java.time.LocalDate;

public class PresenceCountResponse {
    private LocalDate date;
    private long count;

    public PresenceCountResponse() {
    }

    public PresenceCountResponse(LocalDate date, long count) {
        this.date = date;
        this.count = count;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
