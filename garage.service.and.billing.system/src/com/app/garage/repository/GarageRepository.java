package com.app.garage.repository;

import com.app.garage.model.Customer;
import com.app.garage.model.Invoice;
import com.app.garage.model.Part;
import com.app.garage.model.ServiceTicket;
import com.app.garage.model.TicketStatus;
import com.app.garage.model.Vehicle;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

public class GarageRepository {
    private final Map<Long, Customer> customers = new LinkedHashMap<>();
    private final Map<Long, Vehicle> vehicles = new LinkedHashMap<>();
    private final Map<Long, Part> parts = new LinkedHashMap<>();
    private final Map<Long, ServiceTicket> tickets = new LinkedHashMap<>();
    private final Map<Long, Invoice> invoices = new LinkedHashMap<>();

    private final AtomicLong ticketSeq = new AtomicLong(1);
    private final AtomicLong invoiceSeq = new AtomicLong(1);

    public GarageRepository() {
        seedData();
    }

    private void seedData() {
        customers.put(1L, new Customer(1L, "Rahim Uddin", "01711000001"));
        customers.put(2L, new Customer(2L, "Karim Hossain", "01811000002"));

        vehicles.put(1L, new Vehicle(1L, 1L, "DHAKA-METRO-GA-12-3456", "Toyota Corolla 2019"));
        vehicles.put(2L, new Vehicle(2L, 2L, "DHAKA-METRO-KA-11-9876", "Honda Civic 2021"));

        parts.put(1L, new Part(1L, "Engine Oil (4L Synthetic)", new BigDecimal("3200.00"), 15));
        parts.put(2L, new Part(2L, "Brake Pad Set", new BigDecimal("2500.00"), 8));
        parts.put(3L, new Part(3L, "Oil Filter", new BigDecimal("650.00"), 25));

        long t1 = ticketSeq.getAndIncrement();
        long t2 = ticketSeq.getAndIncrement();
        tickets.put(t1, new ServiceTicket(t1, 1L, "Routine oil change and filter replacement", TicketStatus.OPEN));
        tickets.put(t2, new ServiceTicket(t2, 2L, "Front brake squeaking noise", TicketStatus.OPEN));
    }

    public List<Vehicle> findAllVehicles() {
        return vehicles.values().stream()
                .sorted(Comparator.comparingLong(Vehicle::id))
                .toList();
    }

    public List<Part> findAllParts() {
        return parts.values().stream()
                .sorted(Comparator.comparing(Part::name))
                .toList();
    }

    public Optional<Part> findPart(long id) {
        return Optional.ofNullable(parts.get(id));
    }

    public List<ServiceTicket> findOpenTickets() {
        return tickets.values().stream()
                .filter(t -> t.status() != TicketStatus.CLOSED)
                .sorted(Comparator.comparingLong(ServiceTicket::id))
                .toList();
    }

    public Optional<ServiceTicket> findTicket(long id) {
        return Optional.ofNullable(tickets.get(id));
    }

    public ServiceTicket createTicket(long vehicleId, String issueDescription) {
        if (!vehicles.containsKey(vehicleId)) {
            throw new IllegalArgumentException("Vehicle not found: " + vehicleId);
        }
        String cleanIssue = issueDescription == null ? "" : issueDescription.trim();
        if (cleanIssue.isEmpty()) {
            throw new IllegalArgumentException("Issue description cannot be blank");
        }
        long id = ticketSeq.getAndIncrement();
        ServiceTicket ticket = new ServiceTicket(id, vehicleId, cleanIssue, TicketStatus.OPEN);
        tickets.put(id, ticket);
        return ticket;
    }

    public List<Invoice> findAllInvoices() {
        return new ArrayList<>(invoices.values());
    }

    public Snapshot takeSnapshot() {
        return new Snapshot(
                new LinkedHashMap<>(parts),
                new LinkedHashMap<>(tickets),
                new LinkedHashMap<>(invoices),
                invoiceSeq.get()
        );
    }

    public void restore(Snapshot snapshot) {
        parts.clear();
        parts.putAll(snapshot.parts());
        tickets.clear();
        tickets.putAll(snapshot.tickets());
        invoices.clear();
        invoices.putAll(snapshot.invoices());
        invoiceSeq.set(snapshot.invoiceSeq());
    }

    public void savePart(Part part) {
        parts.put(part.id(), part);
    }

    public void saveTicket(ServiceTicket ticket) {
        tickets.put(ticket.id(), ticket);
    }

    public Invoice saveInvoice(long ticketId, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        long id = invoiceSeq.getAndIncrement();
        Invoice invoice = new Invoice(id, ticketId, subtotal, tax, total, LocalDateTime.now());
        invoices.put(id, invoice);
        return invoice;
    }

    public record Snapshot(
            Map<Long, Part> parts,
            Map<Long, ServiceTicket> tickets,
            Map<Long, Invoice> invoices,
            long invoiceSeq
    ) {}
}