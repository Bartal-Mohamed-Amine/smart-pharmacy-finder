package com.pharmacyfinder.service;

import com.azure.ai.documentintelligence.DocumentIntelligenceClient;
import com.azure.ai.documentintelligence.DocumentIntelligenceClientBuilder;
import com.azure.ai.documentintelligence.models.AnalyzeDocumentOptions;
import com.azure.core.credential.AzureKeyCredential;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DocumentIntelligenceService {

    private static final Logger log = LoggerFactory.getLogger(DocumentIntelligenceService.class);
    private final DocumentIntelligenceClient client;

    public DocumentIntelligenceService(
            @Value("${docintel.endpoint}") String endpoint,
            @Value("${docintel.key}") String key) {
        this.client = endpoint.isBlank() || key.isBlank() ? null : new DocumentIntelligenceClientBuilder()
                .endpoint(endpoint)
                .credential(new AzureKeyCredential(key))
                .buildClient();
    }

    public String readText(byte[] fileBytes) {
        if (client == null) {
            throw new IllegalStateException("prescription scanning is not configured");
        }
        var poller = client.beginAnalyzeDocument(
                "prebuilt-read", new AnalyzeDocumentOptions(fileBytes));
        return poller.getFinalResult().getContent();
    }

    public List<String> detectMedicines(byte[] fileBytes, List<String> knownMedicines) {
        String rawText = readText(fileBytes);
        log.info("OCR raw text extracted: {} characters", rawText.length());

        String lowerText = rawText.toLowerCase();
        Set<String> words = new HashSet<>(Arrays.asList(lowerText.split("[^\\p{L}0-9]+")));
        List<String> found = new ArrayList<>();

        for (String med : knownMedicines) {
            String lowerMed = med.toLowerCase();
            // Match single word or multi-word medicines (e.g. "Clavulanic Acid", "Folic Acid")
            if (words.contains(lowerMed) || lowerText.contains(lowerMed)) {
                found.add(med);
            }
        }
        log.info("Detected medicines from prescription: {}", found);
        return found;
    }
}
