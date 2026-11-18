package com.pharmacyfinder.dto;

public class PharmacyStockDto {
    private Integer pharmacyId;
    private String pharmacyName;
    private String address;
    private Double lat;
    private Double lon;
    private Integer quantity;

    // Step 6: Azure Maps distance & travel time
    private Integer distanceMeters;
    private Integer travelTimeSeconds;
    private String distanceKmFormatted;
    private String travelTimeFormatted;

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

    public Integer getDistanceMeters() {
        return distanceMeters;
    }

    public void setDistanceMeters(Integer distanceMeters) {
        this.distanceMeters = distanceMeters;
        if (distanceMeters != null) {
            if (distanceMeters < 1000) {
                this.distanceKmFormatted = distanceMeters + " m";
            } else {
                this.distanceKmFormatted = String.format("%.1f km", distanceMeters / 1000.0);
            }
        }
    }

    public Integer getTravelTimeSeconds() {
        return travelTimeSeconds;
    }

    public void setTravelTimeSeconds(Integer travelTimeSeconds) {
        this.travelTimeSeconds = travelTimeSeconds;
        if (travelTimeSeconds != null) {
            int mins = Math.max(1, (int) Math.round(travelTimeSeconds / 60.0));
            this.travelTimeFormatted = mins + " min";
        }
    }

    public String getDistanceKmFormatted() {
        return distanceKmFormatted;
    }

    public void setDistanceKmFormatted(String distanceKmFormatted) {
        this.distanceKmFormatted = distanceKmFormatted;
    }

    public String getTravelTimeFormatted() {
        return travelTimeFormatted;
    }

    public void setTravelTimeFormatted(String travelTimeFormatted) {
        this.travelTimeFormatted = travelTimeFormatted;
    }
}
