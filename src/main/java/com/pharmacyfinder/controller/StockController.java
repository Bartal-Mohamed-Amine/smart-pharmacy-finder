package com.pharmacyfinder.controller;

import com.pharmacyfinder.dto.AvailableMedicineDto;
import com.pharmacyfinder.dto.StockSearchResult;
import com.pharmacyfinder.service.AzureMapsService;
import com.pharmacyfinder.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class StockController {

    private final StockService stockService;
    private final AzureMapsService azureMapsService;

    // Default demonstration location: Rabat center (Rabat Ville: 34.0171, -6.8373)
    public static final double DEFAULT_LAT = 34.0171;
    public static final double DEFAULT_LON = -6.8373;

    public StockController(StockService stockService, AzureMapsService azureMapsService) {
        this.stockService = stockService;
        this.azureMapsService = azureMapsService;
    }

    /**
     * REST API for Step 5 & Step 6
     * Example: /api/stock/search?medicines=Doliprane,Amoxicillin&lat=34.0171&lon=-6.8373
     */
    @GetMapping("/api/stock/search")
    @ResponseBody
    public StockSearchResult searchStockApi(@RequestParam(name = "medicines", required = false) List<String> medicines,
                                           @RequestParam(name = "query", required = false) String query,
                                           @RequestParam(name = "lat", required = false) Double lat,
                                           @RequestParam(name = "lon", required = false) Double lon) {
        List<String> meds = parseMedicineList(medicines, query);
        StockSearchResult result = stockService.searchStock(meds);

        double patientLat = (lat != null) ? lat : DEFAULT_LAT;
        double patientLon = (lon != null) ? lon : DEFAULT_LON;

        // Step 6: Rank pharmacies for each available medicine using Azure Maps
        for (AvailableMedicineDto availableMed : result.getAvailable()) {
            azureMapsService.rankPharmacies(patientLat, patientLon, availableMed.getPharmacies());
        }

        return result;
    }

    /**
     * Results Web Page (Page 2 in PDF Roadmap):
     * Shows available medicines ranked from nearest to farthest via Azure Maps,
     * unavailable medicines with Notify Me box, and interactive location selector.
     */
    @GetMapping("/results")
    public String showResults(@RequestParam(name = "medicines", required = false) List<String> medicines,
                              @RequestParam(name = "query", required = false) String query,
                              @RequestParam(name = "lat", required = false) Double lat,
                              @RequestParam(name = "lon", required = false) Double lon,
                              Model model) {
        List<String> parsedMeds = parseMedicineList(medicines, query);
        StockSearchResult result = stockService.searchStock(parsedMeds);

        double patientLat = (lat != null) ? lat : DEFAULT_LAT;
        double patientLon = (lon != null) ? lon : DEFAULT_LON;

        // Step 6: Rank pharmacies using Azure Maps REST API
        for (AvailableMedicineDto availableMed : result.getAvailable()) {
            azureMapsService.rankPharmacies(patientLat, patientLon, availableMed.getPharmacies());
        }

        model.addAttribute("allMedications", stockService.getAllMedications());
        model.addAttribute("searchedMedicines", parsedMeds);
        model.addAttribute("available", result.getAvailable());
        model.addAttribute("unavailable", result.getUnavailable());
        model.addAttribute("notFound", result.getNotFoundInCatalog());
        model.addAttribute("patientLat", patientLat);
        model.addAttribute("patientLon", patientLon);

        return "results";
    }

    /**
     * Step 7: Patient submits email for unavailable medicine notification
     */
    @PostMapping("/notify")
    public String registerNotification(@RequestParam("email") String email,
                                       @RequestParam("medicationId") Integer medicationId,
                                       @RequestParam("medicationName") String medicationName,
                                       @RequestParam(name = "lat", required = false) Double lat,
                                       @RequestParam(name = "lon", required = false) Double lon,
                                       RedirectAttributes redirectAttributes) {
        stockService.registerNotification(email, medicationId);
        redirectAttributes.addFlashAttribute("notificationSuccess",
                "Notification alert registered for " + medicationName + "! We will email you at " + email + " as soon as it is restocked.");
        
        String redirectUrl = "redirect:/results?query=" + medicationName;
        if (lat != null && lon != null) {
            redirectUrl += "&lat=" + lat + "&lon=" + lon;
        }
        return redirectUrl;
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
        return Arrays.asList("Doliprane", "Amoxicillin", "Ozempic");
    }
}
