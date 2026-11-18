package com.pharmacyfinder.controller;

import com.pharmacyfinder.dto.StockSearchResult;
import com.pharmacyfinder.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    /**
     * REST API for Step 5 & Step 6
     * Example: /api/stock/search?medicines=Doliprane,Amoxicillin,Ozempic
     */
    @GetMapping("/api/stock/search")
    @ResponseBody
    public StockSearchResult searchStockApi(@RequestParam(name = "medicines", required = false) List<String> medicines,
                                           @RequestParam(name = "query", required = false) String query) {
        List<String> meds = parseMedicineList(medicines, query);
        return stockService.searchStock(meds);
    }

    /**
     * Results Web Page (Page 2 in PDF Roadmap):
     * Shows available & unavailable medicines with stock counts and Notify Me box
     */
    @GetMapping("/results")
    public String showResults(@RequestParam(name = "medicines", required = false) List<String> medicines,
                              @RequestParam(name = "query", required = false) String query,
                              Model model) {
        List<String> parsedMeds = parseMedicineList(medicines, query);
        StockSearchResult result = stockService.searchStock(parsedMeds);

        model.addAttribute("allMedications", stockService.getAllMedications());
        model.addAttribute("searchedMedicines", parsedMeds);
        model.addAttribute("available", result.getAvailable());
        model.addAttribute("unavailable", result.getUnavailable());
        model.addAttribute("notFound", result.getNotFoundInCatalog());

        return "results";
    }

    /**
     * Step 7 preparation: Patient submits email for unavailable medicine notification
     */
    @PostMapping("/notify")
    public String registerNotification(@RequestParam("email") String email,
                                       @RequestParam("medicationId") Integer medicationId,
                                       @RequestParam("medicationName") String medicationName,
                                       RedirectAttributes redirectAttributes) {
        stockService.registerNotification(email, medicationId);
        redirectAttributes.addFlashAttribute("notificationSuccess",
                "Notification alert registered for " + medicationName + "! We will email you at " + email + " as soon as it is restocked.");
        return "redirect:/results?query=" + medicationName;
    }

    private List<String> parseMedicineList(List<String> medicines, String query) {
        if (medicines != null && !medicines.isEmpty()) {
            return medicines;
        }
        if (query != null && !query.trim().isEmpty()) {
            return Arrays.stream(query.split("[,;\\n]+"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        // Default sample demonstration search if none provided
        return Arrays.asList("Doliprane", "Amoxicillin", "Ozempic");
    }
}
