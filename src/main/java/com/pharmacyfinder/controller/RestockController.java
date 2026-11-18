package com.pharmacyfinder.controller;

import com.pharmacyfinder.service.NotificationService;
import com.pharmacyfinder.service.StockService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
public class RestockController {

    private final JdbcTemplate jdbc;
    private final NotificationService notificationService;
    private final StockService stockService;

    public RestockController(JdbcTemplate jdbc, NotificationService notificationService, StockService stockService) {
        this.jdbc = jdbc;
        this.notificationService = notificationService;
        this.stockService = stockService;
    }

    /**
     * Page 3: Restock simulation page (Roadmap Page 6)
     */
    @GetMapping("/restock-simulation")
    public String showRestockSimulationPage(Model model) {
        // Query medicines that have 0 stock everywhere or pending requests
        String zeroStockSql = """
            SELECT m.id, m.name, ISNULL(SUM(s.quantity), 0) AS total_stock
            FROM medications m
            LEFT JOIN stock s ON m.id = s.medication_id
            GROUP BY m.id, m.name
            HAVING ISNULL(SUM(s.quantity), 0) = 0
            ORDER BY m.name ASC
        """;
        List<Map<String, Object>> outOfStock = jdbc.queryForList(zeroStockSql);
        List<Map<String, Object>> requests = notificationService.getPendingRequests();

        model.addAttribute("outOfStockMedicines", outOfStock);
        model.addAttribute("allMedicines", stockService.getAllMedications());
        model.addAttribute("requests", requests);

        return "restock";
    }

    /**
     * Interactive button action on Page 3: Restocks medicine and sends notification emails
     */
    @PostMapping("/simulate-restock")
    public String simulateRestock(@RequestParam("medicationId") int medicationId,
                                  @RequestParam(name = "quantity", defaultValue = "10") int quantity,
                                  RedirectAttributes redirectAttributes) {
        // Put stock in pharmacy 1
        int updated = jdbc.update(
                "UPDATE stock SET quantity = quantity + ? WHERE pharmacy_id = 1 AND medication_id = ?", quantity, medicationId);
        if (updated == 0) {
            jdbc.update("INSERT INTO stock (pharmacy_id, medication_id, quantity) VALUES (1, ?, ?)", medicationId, quantity);
        }

        // Get medicine name
        String medName = jdbc.queryForObject("SELECT name FROM medications WHERE id = ?", String.class, medicationId);

        // Trigger notification check
        int sent = notificationService.notifyIfRestocked();

        redirectAttributes.addFlashAttribute("successMessage",
                "Restocked " + quantity + " units of " + medName + "! Triggered notifications: " + sent + " email(s) sent via Azure Communication Services.");

        return "redirect:/restock-simulation";
    }

    /**
     * REST API for Step 7: /restock?medicationId=X
     */
    @GetMapping("/restock")
    @ResponseBody
    public String restockApi(@RequestParam("medicationId") int medicationId) {
        int updated = jdbc.update(
                "UPDATE stock SET quantity = 10 WHERE pharmacy_id = 1 AND medication_id = ?", medicationId);
        if (updated == 0) {
            jdbc.update("INSERT INTO stock (pharmacy_id, medication_id, quantity) VALUES (1, ?, 10)", medicationId);
        }
        int sent = notificationService.notifyIfRestocked();
        return "Restocked medicine ID " + medicationId + ". Emails sent: " + sent;
    }
}
