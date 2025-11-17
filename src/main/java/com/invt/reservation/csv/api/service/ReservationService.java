package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.model.FlexibilityReservationResponse;
import com.invt.reservation.csv.api.repository.FlexibilityReservationRepository;

@Service
public class ReservationService {
    
    @Autowired
    private FlexibilityReservationRepository repository;
    
    public List<FlexibilityReservationResponse> getReservations(UUID assetId, UUID marketId) {
        return repository.findByAssetIdAndMarketId(assetId, marketId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    public Page<FlexibilityReservation> getReservationsPage(UUID assetId, UUID marketId, OffsetDateTime from, OffsetDateTime to, Pageable pageable) {
        if (from != null && to != null) {
            return repository.findByAssetIdAndMarketIdAndTimestampBetweenOrderByTimestamp(assetId, marketId, from, to, pageable);
        } else if (from != null) {
            return repository.findByAssetIdAndMarketIdAndTimestampGreaterThanEqualOrderByTimestamp(assetId, marketId, from, pageable);
        } else if (to != null) {
            return repository.findByAssetIdAndMarketIdAndTimestampLessThanEqualOrderByTimestamp(assetId, marketId, to, pageable);
        } else {
            return repository.findByAssetIdAndMarketIdOrderByTimestamp(assetId, marketId, pageable);
        }
    }

    private FlexibilityReservationResponse mapToResponse(FlexibilityReservation entity) {
        // Manual mapping for simple DTO conversion. For extensive mappings or complex transformations,
        // we can consider using a library like MapStruct to reduce boilerplate and improve maintainability.
        FlexibilityReservationResponse response = new FlexibilityReservationResponse();
        response.setId(entity.getId());
        response.setTimestamp(entity.getTimestamp());
        response.setAssetId(entity.getAssetId());
        response.setMarketId(entity.getMarketId());
        response.setPositiveBidId(entity.getPositiveBidId());
        response.setNegativeBidId(entity.getNegativeBidId());
        response.setPositiveValue(entity.getPositiveValue());
        response.setPositiveCapacityPrice(entity.getPositiveCapacityPrice());
        response.setPositiveEnergyPrice(entity.getPositiveEnergyPrice());
        response.setNegativeValue(entity.getNegativeValue());
        response.setNegativeCapacityPrice(entity.getNegativeCapacityPrice());
        response.setNegativeEnergyPrice(entity.getNegativeEnergyPrice());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}
