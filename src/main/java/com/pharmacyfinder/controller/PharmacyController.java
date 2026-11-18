package com.pharmacyfinder.controller;

import com.pharmacyfinder.model.Pharmacy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class PharmacyController {

    private final JdbcTemplate jdbcTemplate;

    public PharmacyController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Web page endpoint displaying pharmacies directory via Thymeleaf (Step 3)
     */
    @GetMapping("/pharmacies")
    public String listPharmacies(Model model) {
        String sql = "SELECT id, name, address, lat, lon FROM pharmacies ORDER BY id ASC";
        List<Pharmacy> pharmacies = jdbcTemplate.query(sql, (rs, rowNum) -> new Pharmacy(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getDouble("lat"),
                rs.getDouble("lon")
        ));
        model.addAttribute("pharmacies", pharmacies);
        return "pharmacies";
    }

    /**
     * REST endpoint returning raw JSON list of pharmacies from Azure SQL
     */
    @GetMapping("/api/pharmacies")
    @ResponseBody
    public List<Pharmacy> getPharmaciesJson() {
        String sql = "SELECT id, name, address, lat, lon FROM pharmacies ORDER BY id ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Pharmacy(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("address"),
                rs.getDouble("lat"),
                rs.getDouble("lon")
        ));
    }
}
