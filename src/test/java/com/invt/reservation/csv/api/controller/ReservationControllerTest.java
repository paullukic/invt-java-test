package com.invt.reservation.csv.api.controller;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.model.FlexibilityReservationResponse;
import com.invt.reservation.csv.api.service.ReservationService;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationControllerTest {
    
    @Autowired 
    MockMvc mockMvc;

    @MockitoBean
    private ReservationService service;

    // JSON Endpoint Tests
    @Test
    void shouldReturn204NoContentWhenNoReservations() throws Exception {
        when(service.getReservations(any(), any())).thenReturn(List.of());
        
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}", UUID.randomUUID(), UUID.randomUUID()))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnReservationsAsJson() throws Exception {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        FlexibilityReservationResponse response = new FlexibilityReservationResponse();
        response.setId(1L);
        response.setAssetId(assetId);
        response.setMarketId(marketId);
        response.setTimestamp(java.time.OffsetDateTime.now());
        response.setUpdatedAt(java.time.OffsetDateTime.now());

        List<FlexibilityReservationResponse> mockList = List.of(response);
        when(service.getReservations(assetId, marketId)).thenReturn(mockList);
        
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}", assetId, marketId))
            .andExpect(status().isOk())
            .andExpect(content().contentType("application/json"))
            .andExpect(jsonPath("$.size()").value(1))
            .andExpect(jsonPath("$[0].id").value(1));
        
        verify(service).getReservations(assetId, marketId);
    }

    // CSV Endpoint Tests
    @Test 
    void shouldReturnBadRequestForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", 
                "invalid-uuid", UUID.randomUUID()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn204NoContentForEmptyCsvExport() throws Exception {
        when(service.getReservationsPage(any(), any(), any(), any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
        
        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", 
                UUID.randomUUID(), UUID.randomUUID()))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));
    }

    @Test 
    void shouldReturnBadRequestForInvalidDateFormat() throws Exception {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId)
                .param("from", "invalid-date"))
                .andExpect(status().isBadRequest());
    }

    @Test 
    void shouldReturnBadRequestWhenFromIsAfterTo() throws Exception {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.parse("2023-01-02T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2023-01-01T00:00:00Z");

        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId)
                .param("from", from.toString())
                .param("to", to.toString())
                .param("total", "false"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldAllowFromEqualsTo() throws Exception {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        OffsetDateTime date = OffsetDateTime.parse("2023-01-01T00:00:00Z");

        when(service.getReservationsPage(any(), any(), any(), any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId)
                .param("from", date.toString())
                .param("to", date.toString())
                .param("total", "false"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnCsvWithContentDispositionHeader() throws Exception {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        
        // Create a mock reservation with data so we get 200 OK response
        FlexibilityReservation mockReservation = 
            new FlexibilityReservation(
                1L,
                OffsetDateTime.parse("2023-01-01T00:00:00Z"),
                assetId,
                marketId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                200000.0,  // kW
                1.5,
                1.5,
                250000.0,  // kW
                2.0,
                2.0,
                OffsetDateTime.now()
            );

        when(service.getReservationsPage(any(), any(), any(), any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(mockReservation)));

        mockMvc.perform(get("/api/v1/flexibility/reservations/{assetId}/market/{marketId}/export", assetId, marketId))
                .andExpect(status().isOk())
                .andExpect(header()
                    .string("Content-Disposition", "attachment; filename=flexibility-reservations.csv"));
    }
    
}