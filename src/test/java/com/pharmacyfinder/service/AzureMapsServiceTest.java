package com.pharmacyfinder.service;

import com.pharmacyfinder.dto.PharmacyStockDto;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Runs without an Azure key, so it covers the straight-line fallback. */
class AzureMapsServiceTest {

    private static final double RABAT_LAT = 34.0171;
    private static final double RABAT_LON = -6.8373;

    private final AzureMapsService maps = new AzureMapsService("");

    private static PharmacyStockDto pharmacy(int id, Double lat, Double lon) {
        return new PharmacyStockDto(id, "Pharmacy " + id, "", lat, lon, 5);
    }

    @Test
    void sortsNearestFirstAndUnknownLocationsLast() {
        List<PharmacyStockDto> list = new ArrayList<>(List.of(
                pharmacy(1, null, null),
                pharmacy(2, 34.0531, -6.7985),
                pharmacy(3, 34.0180, -6.8360)));

        maps.rankPharmacies(RABAT_LAT, RABAT_LON, list);

        assertEquals(List.of(3, 2, 1), list.stream().map(PharmacyStockDto::getPharmacyId).toList());
    }

    @Test
    void oneDegreeOfLatitudeIsAbout111Kilometres() {
        List<PharmacyStockDto> list = new ArrayList<>(List.of(pharmacy(1, 35.0171, RABAT_LON)));

        maps.rankPharmacies(RABAT_LAT, RABAT_LON, list);

        assertEquals(111_195, list.get(0).getDistanceMeters(), 50);
    }

    @Test
    void leavesTheListAloneWithoutAPatientLocation() {
        List<PharmacyStockDto> list = new ArrayList<>(List.of(pharmacy(1, RABAT_LAT, RABAT_LON)));

        maps.rankPharmacies(null, null, list);

        assertNull(list.get(0).getDistanceMeters());
    }
}
