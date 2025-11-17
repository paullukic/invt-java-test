package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private FlexibilityReservationRepository repository;

    // Test data constants
    private static final String TS_1 = "2022-10-24T14:15:22Z";
    private static final String TS_2 = "2022-10-25T14:15:22Z";
    private static final String ASSET_1 = "550e8400-e29b-41d4-a716-446655440000";
    private static final String ASSET_2 = "550e8400-e29b-41d4-a716-446655440001";
    private static final String MARKET_1 = "660e8400-e29b-41d4-a716-446655440000";
    private static final String MARKET_2 = "660e8400-e29b-41d4-a716-446655440001";

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() == 0) {
            // Scenario 1: Same timestamp/asset/market - WILL AGGREGATE when total=true
            // Expected aggregated: positive=300.0, negative=-350.0
            repository.save(createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0));
            repository.save(createReservation(2L, TS_1, ASSET_1, MARKET_1, 200000.0, -300000.0));
            
            // Scenario 2: Different timestamp - separate aggregation groups
            repository.save(createReservation(3L, TS_2, ASSET_1, MARKET_1, 150000.0, -75000.0));
            repository.save(createReservation(4L, TS_2, ASSET_1, MARKET_1, 250000.0, -125000.0));
            
            // Scenario 3: Different asset - separate aggregation groups
            repository.save(createReservation(5L, TS_1, ASSET_2, MARKET_1, 500000.0, -100000.0));
            
            // Scenario 4: Different market - separate aggregation groups
            repository.save(createReservation(6L, TS_1, ASSET_1, MARKET_2, 300000.0, -200000.0));
            
            // Scenario 5: Unique combination - no aggregation (single record)
            repository.save(createReservation(7L, TS_2, ASSET_2, MARKET_2, 1000000.0, -500000.0));
        }
    }

    private FlexibilityReservation createReservation(Long id, String timestamp, String assetId, 
                                                     String marketId, double positive, double negative) {
        FlexibilityReservation r = new FlexibilityReservation();
        r.setId(id);
        r.setTimestamp(OffsetDateTime.parse(timestamp));
        r.setAssetId(UUID.fromString(assetId));
        r.setMarketId(UUID.fromString(marketId));
        r.setPositiveBidId(UUID.randomUUID());
        r.setNegativeBidId(UUID.randomUUID());
        r.setPositiveValue(positive);
        r.setPositiveCapacityPrice(1.5);
        r.setPositiveEnergyPrice(2.5);
        r.setNegativeValue(negative);
        r.setNegativeCapacityPrice(2.0);
        r.setNegativeEnergyPrice(3.0);
        r.setUpdatedAt(OffsetDateTime.now());
        return r;
    }
}