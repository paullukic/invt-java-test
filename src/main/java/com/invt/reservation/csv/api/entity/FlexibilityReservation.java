package com.invt.reservation.csv.api.entity;

import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "flexibility_reservations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FlexibilityReservation {
    @Id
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


    private static final double KW_TO_MW_FACTOR = 1000.0;

    public Double getPositiveValueMW() {
        return positiveValue != null ? positiveValue / KW_TO_MW_FACTOR : null;
    }
    
    public Double getNegativeValueMW() {
        return negativeValue != null ? negativeValue / KW_TO_MW_FACTOR : null;
    }

    /**
     * Converts this entity to a CSV row with power values in MW (converted from kW).
     * Uses getters for conversion to avoid mutating the entity.
     */
    public String[] toCsvRow() {
        return new String[] {
            this.timestamp.toString(),
            this.assetId.toString(),
            this.marketId.toString(),
            this.positiveBidId != null ? this.positiveBidId.toString() : "",
            this.negativeBidId != null ? this.negativeBidId.toString() : "",
            this.getPositiveValueMW() != null ? this.getPositiveValueMW().toString() : "",
            this.positiveCapacityPrice != null ? this.positiveCapacityPrice.toString() : "",
            this.positiveEnergyPrice != null ? this.positiveEnergyPrice.toString() : "",
            this.getNegativeValueMW() != null ? this.getNegativeValueMW().toString() : "",
            this.negativeCapacityPrice != null ? this.negativeCapacityPrice.toString() : "",
            this.negativeEnergyPrice != null ? this.negativeEnergyPrice.toString() : "",
            this.updatedAt.toString()
        };
    }
}