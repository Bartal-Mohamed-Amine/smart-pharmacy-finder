package com.pharmacyfinder.controller;

import com.pharmacyfinder.service.DocumentIntelligenceService;
import com.pharmacyfinder.service.StockService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class OcrTestController {

    private final DocumentIntelligenceService docIntel;
    private final StockService stockService;

    public OcrTestController(DocumentIntelligenceService docIntel, StockService stockService) {
        this.docIntel = docIntel;
        this.stockService = stockService;
    }

    @PostMapping("/test-ocr")
    public Object testOcr(@RequestParam("file") MultipartFile file) throws Exception {
        List<String> known = stockService.getAllMedicineNames();
        List<String> detected = docIntel.detectMedicines(file.getBytes(), known);
        return stockService.searchStock(detected);
    }}