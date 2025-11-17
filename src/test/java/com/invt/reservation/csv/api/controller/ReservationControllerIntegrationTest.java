package com.invt.reservation.csv.api.controller;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.invt.reservation.csv.api.config.TestContainersConfig;
import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfig.class)
@ActiveProfiles("test")
@Transactional
public class ReservationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FlexibilityReservationRepository repository;

    @Test
    void shouldReturnJsonReservationsFromRealDatabase() throws Exception {
        // Given
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        FlexibilityReservation reservation = new FlexibilityReservation();
        reservation.setId(5L);
        reservation.setAssetId(assetId);
        reservation.setMarketId(marketId);
        reservation.setTimestamp(OffsetDateTime.parse("2023-10-15T10:30:00Z"));
        reservation.setPositiveBidId(UUID.randomUUID());
        reservation.setNegativeBidId(UUID.randomUUID());
        reservation.setPositiveValue(180000.0);
        reservation.setNegativeValue(-90000.0);
        reservation.setUpdatedAt(OffsetDateTime.now());

        repository.save(reservation);

        // When & Then
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}", assetId, marketId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assetId").value(assetId.toString()))
                .andExpect(jsonPath("$[0].marketId").value(marketId.toString()));
    }

    @Test
    void shouldReturnCsvFromRealDatabase() throws Exception {
        // Given
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        FlexibilityReservation reservation = new FlexibilityReservation();
        reservation.setId(6L);
        reservation.setAssetId(assetId);
        reservation.setMarketId(marketId);
        reservation.setTimestamp(OffsetDateTime.parse("2023-11-01T14:00:00Z"));
        reservation.setPositiveBidId(UUID.randomUUID());
        reservation.setNegativeBidId(UUID.randomUUID());
        reservation.setPositiveValue(250000.0);
        reservation.setNegativeValue(-125000.0);
        reservation.setUpdatedAt(OffsetDateTime.now());

        repository.save(reservation);

        // When & Then
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv; charset=UTF-8"))
                .andExpect(header().string("Content-Disposition", "attachment; filename=flexibility-reservations.csv"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("timestamp")));
    }

    @Test
    void shouldReturnNoContentForEmptyResults() throws Exception {
        // Given
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        // When & Then
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId))
                .andExpect(status().isNoContent());
    }
}