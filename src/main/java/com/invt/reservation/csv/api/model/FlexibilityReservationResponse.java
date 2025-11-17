package com.invt.reservation.csv.api.model;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for flexibility reservation responses in the API.
 * Represents the structure returned by API endpoints like /api/v1/flexibility/reservations/{assetId}/market/{marketId}.
 * Named "Response" to distinguish it from potential DB entities (e.g., FlexibilityReservation).
 * Since the DB is mocked, this serves as the primary model for API data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlexibilityReservationResponse {
    @NotNull
    private Long id;
    
    @NotNull
    private OffsetDateTime timestamp;

    @NotNull
    private UUID assetId;

    @NotNull
    private UUID marketId;

    private UUID positiveBidId;
    
    private UUID negativeBidId;

    private Double positiveValue;

    private Double positiveCapacityPrice;

    private Double positiveEnergyPrice;

    private Double negativeValue;

    private Double negativeCapacityPrice;

    private Double negativeEnergyPrice;

    @NotNull
    private OffsetDateTime updatedAt;
}
