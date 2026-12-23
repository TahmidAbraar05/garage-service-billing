package com.app.garage.ui;

import com.app.garage.model.Invoice;
import com.app.garage.model.Part;
import com.app.garage.model.ServiceTicket;
import com.app.garage.model.Vehicle;
import com.app.garage.repository.GarageRepository;
import com.app.garage.service.BillingService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final GarageRepository repository = new GarageRepository();
    private final BillingService billingService = new BillingService(repository);

    public void start() {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Garage Service & Billing ===");
            System.out.println("1. View vehicles");
            System.out.println("2. View open tickets");
            System.out.println("3. View parts inventory");
            System.out.println("4. Create service ticket");
            System.out.println("5. Close ticket & generate invoice");
            System.out.println("6. View invoices");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printVehicles();
                    case "2" -> printOpenTickets();
                    case "3" -> printInventory();
                    case "4" -> createTicket(scanner);
                    case "5" -> handleBilling(scanner);
                    case "6" -> printInvoices();
                    case "0" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format.");
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printVehicles() {
        List<Vehicle> vehicles = repository.findAllVehicles();
        for (Vehicle v : vehicles) {
            System.out.printf("#%d | Customer %d | %s | %s%n",
                    v.id(), v.customerId(), v.plateNumber(), v.brandModel());
        }
    }

    private void printOpenTickets() {
        List<ServiceTicket> tickets = repository.findOpenTickets();
        if (tickets.isEmpty()) {
            System.out.println("No open tickets.");
            return;
        }
        for (ServiceTicket t : tickets) {
            System.out.printf("#%d | Vehicle %d | %s | %s%n",
                    t.id(), t.vehicleId(), t.status(), t.issueDescription());
        }
    }

    private void printInventory() {
        for (Part p : repository.findAllParts()) {
            System.out.printf("#%d | %s | Price: %.2f | Stock: %d%n",
                    p.id(), p.name(), p.unitPrice(), p.stock());
        }
    }

    private void createTicket(Scanner scanner) {
        System.out.print("Vehicle ID: ");
        long vehicleId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Issue description: ");
        String issue = scanner.nextLine().trim();
        ServiceTicket ticket = repository.createTicket(vehicleId, issue);
        System.out.printf("Created ticket #%d (%s)%n", ticket.id(), ticket.status());
    }

    private void handleBilling(Scanner scanner) {
        System.out.print("Ticket ID: ");
        long ticketId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Part ID: ");
        long partId = Long.parseLong(scanner.nextLine().trim());
        System.out.print("Quantity used: ");
        int qty = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Labor fee: ");
        BigDecimal laborFee = new BigDecimal(scanner.nextLine().trim());

        Invoice invoice = billingService.closeTicketAndBill(ticketId, partId, qty, laborFee);
        System.out.printf("Invoice #%d created | Subtotal: %.2f | Tax: %.2f | Total: %.2f%n",
                invoice.id(), invoice.subtotal(), invoice.tax(), invoice.total());
    }

    private void printInvoices() {
        List<Invoice> list = repository.findAllInvoices();
        if (list.isEmpty()) {
            System.out.println("No invoices yet.");
            return;
        }
        for (Invoice inv : list) {
            System.out.printf("Invoice #%d | Ticket #%d | Subtotal: %.2f | Tax: %.2f | Total: %.2f%n",
                    inv.id(), inv.ticketId(), inv.subtotal(), inv.tax(), inv.total());
        }
    }
}