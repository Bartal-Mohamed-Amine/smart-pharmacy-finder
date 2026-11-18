package com.pharmacyfinder.controller;

import com.pharmacyfinder.dto.StockSearchResult;
import com.pharmacyfinder.service.DocumentIntelligenceService;
import com.pharmacyfinder.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PrescriptionController {

    private final DocumentIntelligenceService docIntel;
    private final StockService stockService;

    public PrescriptionController(DocumentIntelligenceService docIntel, StockService stockService) {
        this.docIntel = docIntel;
        this.stockService = stockService;
    }

    /**
     * Page 1: Upload Prescription form (Roadmap Step 4)
     */
    @GetMapping("/upload")
    public String showUploadPage() {
        return "upload";
    }

    /**
     * Handle Prescription file upload, run OCR via Document Intelligence,
     * detect medicines, and redirect to Results page (Page 2)
     */
    @PostMapping("/upload")
    public String processPrescription(@RequestParam("file") MultipartFile file,
                                      RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a prescription image or document to upload.");
            return "redirect:/upload";
        }

        try {
            List<String> knownMedicines = stockService.getAllMedicineNames();
            List<String> detectedMedicines = docIntel.detectMedicines(file.getBytes(), knownMedicines);

            if (detectedMedicines.isEmpty()) {
                redirectAttributes.addFlashAttribute("warning", 
                        "OCR completed, but no recognized medications from our catalog were found in the uploaded image. You can search manually below.");
                return "redirect:/results";
            }

            redirectAttributes.addFlashAttribute("detectedMedicines", detectedMedicines);
            redirectAttributes.addFlashAttribute("ocrSuccess", 
                    "Prescription successfully scanned! Detected: " + String.join(", ", detectedMedicines));
            return "redirect:/results?query=" + String.join(",", detectedMedicines);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "OCR Processing failed: " + e.getMessage());
            return "redirect:/upload";
        }
    }
}
