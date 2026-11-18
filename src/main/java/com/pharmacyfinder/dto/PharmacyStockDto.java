package com.pharmacyfinder.dto;

public class PharmacyStockDto {
    private Integer pharmacyId;
    private String pharmacyName;
    private String address;
    private Double lat;
    private Double lon;
    private Integer quantity;

    public PharmacyStockDto() {
    }

    public PharmacyStockDto(Integer pharmacyId, String pharmacyName, String address, Double lat, Double lon, Integer quantity) {
        this.pharmacyId = pharmacyId;
        this.pharmacyName = pharmacyName;
        this.address = address;
        this.lat = lat;
        this.lon = lon;
        this.quantity = quantity;
    }

    public Integer getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(Integer pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getPharmacyName() {
        return pharmacyName;
    }

    public void setPharmacyName(String pharmacyName) {
        this.pharmacyName = pharmacyName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public Double getLon() {
        return lon;
    }

    public void setLon(Double lon) {
        this.lon = lon;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
