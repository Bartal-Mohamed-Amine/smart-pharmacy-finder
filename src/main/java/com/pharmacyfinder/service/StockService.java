package com.pharmacyfinder.service;

import com.pharmacyfinder.dto.AvailableMedicineDto;
import com.pharmacyfinder.dto.PharmacyStockDto;
import com.pharmacyfinder.dto.StockSearchResult;
import com.pharmacyfinder.dto.UnavailableMedicineDto;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StockService {

    private final JdbcTemplate jdbcTemplate;

    public StockService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Step 5 core logic:
     * 1. Query stock for each detected medicine
     * 2. Split into available medicines (where quantity > 0) and unavailable
     * 3. Retain pharmacy ID, name, lat, lon for the subsequent Maps ranking step
     */
    public StockSearchResult searchStock(List<String> medicineNames) {
        StockSearchResult result = new StockSearchResult();
        if (medicineNames == null || medicineNames.isEmpty()) {
            return result;
        }

        Set<String> processedNames = new HashSet<>();

        for (String rawName : medicineNames) {
            if (rawName == null || rawName.trim().isEmpty()) {
                continue;
            }
            String name = rawName.trim();
            String lowerName = name.toLowerCase();
            if (processedNames.contains(lowerName)) {
                continue;
            }
            processedNames.add(lowerName);

            // 1. Find medication in DB
            Integer medicationId = null;
            String canonicalName = name;
            try {
                String findSql = "SELECT id, name FROM medications WHERE LOWER(name) = LOWER(?)";
                Map<String, Object> medRow = jdbcTemplate.queryForMap(findSql, name);
                medicationId = (Integer) medRow.get("id");
                canonicalName = (String) medRow.get("name");
            } catch (EmptyResultDataAccessException e) {
                // Try fuzzy / partial match
                try {
                    String partialSql = "SELECT TOP 1 id, name FROM medications WHERE LOWER(name) LIKE LOWER(?)";
                    Map<String, Object> medRow = jdbcTemplate.queryForMap(partialSql, "%" + name + "%");
                    medicationId = (Integer) medRow.get("id");
                    canonicalName = (String) medRow.get("name");
                } catch (EmptyResultDataAccessException ex) {
                    result.getNotFoundInCatalog().add(name);
                    continue;
                }
            }

            // 2. Query pharmacies with quantity > 0
            String stockSql = """
                SELECT p.id AS pharmacy_id, p.name AS pharmacy_name, p.address, p.lat, p.lon, s.quantity
                FROM stock s
                JOIN pharmacies p ON s.pharmacy_id = p.id
                WHERE s.medication_id = ? AND s.quantity > 0
                ORDER BY s.quantity DESC
            """;

            List<PharmacyStockDto> pharmaciesWithStock = jdbcTemplate.query(
                    stockSql,
                    (rs, rowNum) -> new PharmacyStockDto(
                            rs.getInt("pharmacy_id"),
                            rs.getString("pharmacy_name"),
                            rs.getString("address"),
                            rs.getDouble("lat"),
                            rs.getDouble("lon"),
                            rs.getInt("quantity")
                    ),
                    medicationId
            );

            // 3. Split results into Available or Unavailable
            if (!pharmaciesWithStock.isEmpty()) {
                result.getAvailable().add(new AvailableMedicineDto(medicationId, canonicalName, pharmaciesWithStock));
            } else {
                result.getUnavailable().add(new UnavailableMedicineDto(medicationId, canonicalName));
            }
        }

        return result;
    }

    /**
     * Retrieve all medications in catalog for UI dropdown / selection
     */
    public List<Map<String, Object>> getAllMedications() {
        String sql = "SELECT id, name FROM medications ORDER BY name ASC";
        return jdbcTemplate.queryForList(sql);
    }
    public List<String> getAllMedicineNames() {
        return jdbcTemplate.queryForList("SELECT name FROM medications", String.class);
    }
    /**
     * Register an out-of-stock notification request into requests table
     */
    public void registerNotification(String email, Integer medicationId) {
        String sql = "INSERT INTO requests (email, medication_id, notified) VALUES (?, ?, 0)";
        jdbcTemplate.update(sql, email, medicationId);
    }
}
