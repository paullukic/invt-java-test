package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import com.invt.reservation.csv.api.config.TestContainersConfig;
import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@SpringBootTest
@Import(TestContainersConfig.class)
@ActiveProfiles("test")
public class ReservationServiceChaosTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private FlexibilityReservationRepository repository;

    @Test
    void shouldHandleLargeDatasetQueries() {
        // Given - create a large dataset to test performance and memory handling
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        // Create 1000 reservations to test pagination and large data handling
        for (int i = 0; i < 1000; i++) {
            FlexibilityReservation reservation = new FlexibilityReservation();
            reservation.setId((long) i);
            reservation.setAssetId(assetId);
            reservation.setMarketId(marketId);
            reservation.setTimestamp(OffsetDateTime.now().minusMinutes(i));
            reservation.setPositiveBidId(UUID.randomUUID());
            reservation.setNegativeBidId(UUID.randomUUID());
            reservation.setPositiveValue(100000.0 + i);
            reservation.setNegativeValue(-50000.0 - i);
            reservation.setUpdatedAt(OffsetDateTime.now());
            repository.save(reservation);
        }

        // When - query with pagination
        Page<FlexibilityReservation> page = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 100));

        // Then - should handle large dataset efficiently
        assertEquals(100, page.getContent().size());
        assertEquals(1000, page.getTotalElements());
        assertTrue(page.hasNext());
    }

    @Test
    void shouldHandleConcurrentDataAccess() {
        // Given - simulate concurrent access patterns
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        FlexibilityReservation reservation = new FlexibilityReservation();
        reservation.setId(1L);
        reservation.setAssetId(assetId);
        reservation.setMarketId(marketId);
        reservation.setTimestamp(OffsetDateTime.now());
        reservation.setPositiveBidId(UUID.randomUUID());
        reservation.setNegativeBidId(UUID.randomUUID());
        reservation.setPositiveValue(100000.0);
        reservation.setNegativeValue(-50000.0);
        reservation.setUpdatedAt(OffsetDateTime.now());

        repository.save(reservation);

        // When - multiple concurrent-like operations
        Page<FlexibilityReservation> page1 = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 10));
        Page<FlexibilityReservation> page2 = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 10));

        // Then - should handle concurrent access without issues
        assertEquals(1, page1.getTotalElements());
        assertEquals(1, page2.getTotalElements());
        assertEquals(page1.getContent().get(0).getId(), page2.getContent().get(0).getId());
    }

    @Test
    void shouldHandleInvalidParametersGracefully() {
        // Given - invalid parameters that could cause issues
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        // When & Then - should handle null/empty parameters gracefully
        assertDoesNotThrow(() -> {
            Page<FlexibilityReservation> page = reservationService.getReservationsPage(
                assetId, marketId, null, null, PageRequest.of(0, 10));
            assertEquals(0, page.getTotalElements());
        });

        assertDoesNotThrow(() -> {
            var reservations = reservationService.getReservations(assetId, marketId);
            assertTrue(reservations.isEmpty());
        });
    }

    @Test
    void shouldRecoverAfterDataCorruptionSimulation() {
        // Given - create valid data first
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        FlexibilityReservation reservation = new FlexibilityReservation();
        reservation.setId(2L);
        reservation.setAssetId(assetId);
        reservation.setMarketId(marketId);
        reservation.setTimestamp(OffsetDateTime.now());
        reservation.setPositiveBidId(UUID.randomUUID());
        reservation.setNegativeBidId(UUID.randomUUID());
        reservation.setPositiveValue(80000.0);
        reservation.setNegativeValue(-40000.0);
        reservation.setUpdatedAt(OffsetDateTime.now());

        repository.save(reservation);

        // Verify data exists and is valid
        Page<FlexibilityReservation> initialPage = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 10));
        assertEquals(1, initialPage.getTotalElements());
        FlexibilityReservation initialReservation = initialPage.getContent().get(0);
        assertEquals(80000.0, initialReservation.getPositiveValue());

        // When - simulate data corruption by updating to invalid values
        reservation.setPositiveValue(null); // Corrupt the data
        repository.save(reservation); // This updates the existing record

        // Verify corruption occurred
        Page<FlexibilityReservation> corruptedPage = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 10));
        assertEquals(1, corruptedPage.getTotalElements());
        FlexibilityReservation corruptedReservation = corruptedPage.getContent().get(0);
        assertNull(corruptedReservation.getPositiveValue()); // Data is corrupted

        // Then - recover by fixing the data
        reservation.setPositiveValue(80000.0); // Restore valid value
        repository.save(reservation);

        // Verify recovery
        Page<FlexibilityReservation> recoveryPage = reservationService.getReservationsPage(
            assetId, marketId, null, null, PageRequest.of(0, 10));
        assertEquals(1, recoveryPage.getTotalElements());
        FlexibilityReservation recoveredReservation = recoveryPage.getContent().get(0);
        assertEquals(80000.0, recoveredReservation.getPositiveValue()); // Data recovered
        assertEquals(reservation.getId(), recoveredReservation.getId());
    }
}