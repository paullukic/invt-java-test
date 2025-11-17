package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import com.invt.reservation.csv.api.config.TestContainersConfig;
import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.model.FlexibilityReservationResponse;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@SpringBootTest
@Import(TestContainersConfig.class)
@ActiveProfiles("test")
@Transactional
public class ReservationServiceIntegrationTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private FlexibilityReservationRepository repository;

    @Test
    void shouldFetchReservationsFromRealDatabase() {
        // Given - setup test data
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

        // When
        List<FlexibilityReservationResponse> responses = reservationService.getReservations(assetId, marketId);

        // Then
        assertEquals(1, responses.size());
        assertEquals(assetId, responses.get(0).getAssetId());
        assertEquals(marketId, responses.get(0).getMarketId());
    }

    @Test
    void shouldFetchPagedReservationsWithFiltering() {
        // Given
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.parse("2023-01-01T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2023-12-31T23:59:59Z");

        FlexibilityReservation reservation = new FlexibilityReservation();
        reservation.setId(2L);
        reservation.setAssetId(assetId);
        reservation.setMarketId(marketId);
        reservation.setTimestamp(OffsetDateTime.parse("2023-06-15T12:00:00Z"));
        reservation.setPositiveBidId(UUID.randomUUID());
        reservation.setNegativeBidId(UUID.randomUUID());
        reservation.setPositiveValue(200000.0);
        reservation.setNegativeValue(-100000.0);
        reservation.setUpdatedAt(OffsetDateTime.now());

        repository.save(reservation);

        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<FlexibilityReservation> page = reservationService.getReservationsPage(assetId, marketId, from, to, pageable);

        // Then
        assertEquals(1, page.getTotalElements());
        assertEquals(1, page.getContent().size());
        assertEquals(reservation.getId(), page.getContent().get(0).getId());
    }

    @Test
    void shouldHandleEmptyResults() {
        // Given
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<FlexibilityReservation> page = reservationService.getReservationsPage(assetId, marketId, null, null, pageable);
        List<FlexibilityReservationResponse> responses = reservationService.getReservations(assetId, marketId);

        // Then
        assertEquals(0, page.getTotalElements());
        assertTrue(page.getContent().isEmpty());
        assertTrue(responses.isEmpty());
    }
}