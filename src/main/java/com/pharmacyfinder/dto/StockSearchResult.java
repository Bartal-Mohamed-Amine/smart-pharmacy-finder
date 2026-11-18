package com.pharmacyfinder.dto;

import java.util.ArrayList;
import java.util.List;

public class StockSearchResult {
    private List<AvailableMedicineDto> available = new ArrayList<>();
    private List<UnavailableMedicineDto> unavailable = new ArrayList<>();
    private List<String> notFoundInCatalog = new ArrayList<>();

    public StockSearchResult() {
    }

    public StockSearchResult(List<AvailableMedicineDto> available, List<UnavailableMedicineDto> unavailable, List<String> notFoundInCatalog) {
        this.available = available;
        this.unavailable = unavailable;
        this.notFoundInCatalog = notFoundInCatalog;
    }

    public List<AvailableMedicineDto> getAvailable() {
        return available;
    }

    public void setAvailable(List<AvailableMedicineDto> available) {
        this.available = available;
    }

    public List<UnavailableMedicineDto> getUnavailable() {
        return unavailable;
    }

    public void setUnavailable(List<UnavailableMedicineDto> unavailable) {
        this.unavailable = unavailable;
    }

    public List<String> getNotFoundInCatalog() {
        return notFoundInCatalog;
    }

    public void setNotFoundInCatalog(List<String> notFoundInCatalog) {
        this.notFoundInCatalog = notFoundInCatalog;
    }
}
