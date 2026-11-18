package com.pharmacyfinder.dto;

import java.util.List;

public class AvailableMedicineDto {
    private Integer medicineId;
    private String medicineName;
    private List<PharmacyStockDto> pharmacies;

    public AvailableMedicineDto() {
    }

    public AvailableMedicineDto(Integer medicineId, String medicineName, List<PharmacyStockDto> pharmacies) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.pharmacies = pharmacies;
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public List<PharmacyStockDto> getPharmacies() {
        return pharmacies;
    }

    public void setPharmacies(List<PharmacyStockDto> pharmacies) {
        this.pharmacies = pharmacies;
    }
}
