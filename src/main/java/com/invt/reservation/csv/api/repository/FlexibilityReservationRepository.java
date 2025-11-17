package com.invt.reservation.csv.api.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;

@Repository
public interface FlexibilityReservationRepository extends JpaRepository<FlexibilityReservation, Long> {
    
    List<FlexibilityReservation> findByAssetIdAndMarketId(UUID assetId, UUID marketId);
    
    List<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampGreaterThanEqual(
        UUID assetId, UUID marketId, OffsetDateTime from);
    
    List<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampLessThanEqual(
        UUID assetId, UUID marketId, OffsetDateTime to);
    
    List<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampBetween(
        UUID assetId, UUID marketId, OffsetDateTime from, OffsetDateTime to);
    
    // Pageable methods for streaming
    Page<FlexibilityReservation> findByAssetIdAndMarketIdOrderByTimestamp(
        UUID assetId, UUID marketId, Pageable pageable);
    
    Page<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampGreaterThanEqualOrderByTimestamp(
        UUID assetId, UUID marketId, OffsetDateTime from, Pageable pageable);
    
    Page<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampLessThanEqualOrderByTimestamp(
        UUID assetId, UUID marketId, OffsetDateTime to, Pageable pageable);
    
    Page<FlexibilityReservation> findByAssetIdAndMarketIdAndTimestampBetweenOrderByTimestamp(
        UUID assetId, UUID marketId, OffsetDateTime from, OffsetDateTime to, Pageable pageable);
}