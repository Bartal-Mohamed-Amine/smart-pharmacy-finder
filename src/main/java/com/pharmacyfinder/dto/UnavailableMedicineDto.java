package com.pharmacyfinder.dto;

public class UnavailableMedicineDto {
    private Integer medicineId;
    private String medicineName;

    public UnavailableMedicineDto() {
    }

    public UnavailableMedicineDto(Integer medicineId, String medicineName) {
        this.medicineId = medicineId;
        this.medicineName = medicineName;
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
}
