package com.pharmacyfinder.service;

import com.azure.ai.documentintelligence.DocumentIntelligenceClient;
import com.azure.ai.documentintelligence.DocumentIntelligenceClientBuilder;
import com.azure.ai.documentintelligence.models.AnalyzeDocumentOptions;
import com.azure.core.credential.AzureKeyCredential;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class DocumentIntelligenceService {

    private final DocumentIntelligenceClient client;

    public DocumentIntelligenceService(
            @Value("${docintel.endpoint}") String endpoint,
            @Value("${docintel.key}") String key) {
        this.client = new DocumentIntelligenceClientBuilder()
                .endpoint(endpoint)
                .credential(new AzureKeyCredential(key))
                .buildClient();
    }

    public String readText(byte[] fileBytes) {
        var poller = client.beginAnalyzeDocument(
                "prebuilt-read", new AnalyzeDocumentOptions(fileBytes));
        return poller.getFinalResult().getContent();
    }
    public List<String> detectMedicines(byte[] fileBytes, List<String> knownMedicines) {
        String text = readText(fileBytes).toLowerCase();
        Set<String> words = new HashSet<>(Arrays.asList(text.split("[^\\p{L}0-9]+")));
        List<String> found = new ArrayList<>();
        for (String med : knownMedicines) {
            if (words.contains(med.toLowerCase())) {
                found.add(med);
            }
        }
        return found;
    }
}