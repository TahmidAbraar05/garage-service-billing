package com.app.garage.service;

import com.app.garage.model.Invoice;
import com.app.garage.model.Part;
import com.app.garage.model.ServiceTicket;
import com.app.garage.model.TicketStatus;
import com.app.garage.repository.GarageRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class BillingService {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.15");

    private final GarageRepository repository;

    public BillingService(GarageRepository repository) {
        this.repository = repository;
    }

    public synchronized Invoice closeTicketAndBill(long ticketId, long partId, int quantityUsed, BigDecimal laborFee) {
        if (quantityUsed <= 0) {
            throw new IllegalArgumentException("Quantity used must be greater than zero");
        }
        if (laborFee == null || laborFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Labor fee cannot be negative");
        }

        GarageRepository.Snapshot snapshot = repository.takeSnapshot();
        try {
            ServiceTicket ticket = repository.findTicket(ticketId)
                    .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
            if (ticket.status() == TicketStatus.CLOSED) {
                throw new IllegalStateException("Ticket is already CLOSED: " + ticketId);
            }

            Part part = repository.findPart(partId)
                    .orElseThrow(() -> new IllegalArgumentException("Part not found: " + partId));
            if (part.stock() < quantityUsed) {
                throw new IllegalStateException("Insufficient stock for part: " + part.name());
            }

            repository.savePart(part.withStock(part.stock() - quantityUsed));

            BigDecimal partsCost = part.unitPrice().multiply(BigDecimal.valueOf(quantityUsed));
            BigDecimal subtotal = partsCost.add(laborFee).setScale(2, RoundingMode.HALF_UP);
            BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

            Invoice invoice = repository.saveInvoice(ticketId, subtotal, tax, total);
            repository.saveTicket(ticket.withStatus(TicketStatus.CLOSED));
            return invoice;
        } catch (RuntimeException ex) {
            repository.restore(snapshot);
            throw ex;
        }
    }
}