package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.model.FlexibilityReservationResponse;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@SpringBootTest
public class ReservationServiceTest {

    @Autowired
    private ReservationService service;

    @MockitoBean
    private FlexibilityReservationRepository repository;
    
    @Test
    void shouldReturnEmptyListWhenNoEntities() {
        
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        when(repository.findByAssetIdAndMarketId(assetId, marketId)).thenReturn(List.of());
        
        List<FlexibilityReservationResponse> responses = service.getReservations(assetId, marketId);
        
        assertEquals(0, responses.size());
        verify(repository).findByAssetIdAndMarketId(assetId, marketId);
    }

    @Test
    void shouldReturnMappedResponsesWhenRepositoryReturnsEntities() {

        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        FlexibilityReservation entity = new FlexibilityReservation();
        entity.setId(1L);
        entity.setAssetId(assetId);
        entity.setMarketId(marketId);
        entity.setTimestamp(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());

        when(repository.findByAssetIdAndMarketId(assetId, marketId)).thenReturn(List.of(entity));
        
        List<FlexibilityReservationResponse> responses = service.getReservations(assetId, marketId);
        
        assertEquals(1, responses.size());
        FlexibilityReservationResponse response = responses.get(0);
        assertEquals(entity.getId(), response.getId());
        assertEquals(entity.getAssetId(), response.getAssetId());
        assertEquals(entity.getMarketId(), response.getMarketId());
        assertEquals(entity.getUpdatedAt(), response.getUpdatedAt());

        verify(repository).findByAssetIdAndMarketId(assetId, marketId);
    }

    @Test
    void shouldNotDoubleConvert() {
        FlexibilityReservation entity = new FlexibilityReservation();
        entity.setPositiveValue(1000.0);
        entity.setNegativeValue(-2000.0);
        
        // Test that conversion is idempotent (calling multiple times gives same result)
        assertEquals(1.0, entity.getPositiveValueMW());
        assertEquals(1.0, entity.getPositiveValueMW()); // Called again - still 1.0
        assertEquals(1.0, entity.getPositiveValueMW()); // Called third time - still 1.0
        
        assertEquals(-2.0, entity.getNegativeValueMW());
        assertEquals(-2.0, entity.getNegativeValueMW()); // Still -2.0
        
        // Verify original values are unchanged (no mutation)
        assertEquals(1000.0, entity.getPositiveValue());
        assertEquals(-2000.0, entity.getNegativeValue());
    }

    @Test
    void shouldReturnEmptyPageWhenNoEntities() {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findByAssetIdAndMarketIdOrderByTimestamp(assetId, marketId, pageable))
            .thenReturn(Page.empty(pageable));
        
        Page<FlexibilityReservation> page = service.getReservationsPage(assetId, marketId, null, null, pageable);
        
        assertEquals(0, page.getTotalElements());
        assertEquals(0, page.getContent().size());
        verify(repository).findByAssetIdAndMarketIdOrderByTimestamp(assetId, marketId, pageable);
    }

    @Test
    void shouldReturnPagedEntitiesWithFiltering() {
        UUID assetId = UUID.randomUUID();
        UUID marketId = UUID.randomUUID();
        OffsetDateTime from = OffsetDateTime.parse("2023-01-01T00:00:00Z");
        OffsetDateTime to = OffsetDateTime.parse("2023-12-31T23:59:59Z");
        Pageable pageable = PageRequest.of(0, 10);
        
        FlexibilityReservation entity = new FlexibilityReservation();
        entity.setId(1L);
        entity.setAssetId(assetId);
        entity.setMarketId(marketId);
        entity.setTimestamp(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        
        Page<FlexibilityReservation> mockPage = new PageImpl<>(List.of(entity), pageable, 1);
        when(repository.findByAssetIdAndMarketIdAndTimestampBetweenOrderByTimestamp(assetId, marketId, from, to, pageable))
            .thenReturn(mockPage);
        
        Page<FlexibilityReservation> result = service.getReservationsPage(assetId, marketId, from, to, pageable);
        
        assertEquals(1, result.getTotalElements());
        assertEquals(entity.getId(), result.getContent().get(0).getId());
        verify(repository).findByAssetIdAndMarketIdAndTimestampBetweenOrderByTimestamp(assetId, marketId, from, to, pageable);
    }

}
