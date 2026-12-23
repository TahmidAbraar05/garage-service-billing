package com.app.garage.model;

public record ServiceTicket(long id, long vehicleId, String issueDescription, TicketStatus status) {
    public ServiceTicket withStatus(TicketStatus newStatus) {
        return new ServiceTicket(id, vehicleId, issueDescription, newStatus);
    }
}