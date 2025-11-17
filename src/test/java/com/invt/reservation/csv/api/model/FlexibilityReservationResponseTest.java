package com.invt.reservation.csv.api.model;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class FlexibilityReservationResponseTest {

    @Test
    void shouldUseNoArgsConstructor() {
        FlexibilityReservationResponse response = new FlexibilityReservationResponse();

        assertNotNull(response);
        assertEquals(null, response.getId());
    }

    @Test
    void shouldCreateResponseWithAllFields() {

        Long reservationId = Long.MAX_VALUE;

        FlexibilityReservationResponse reservationResponse = new FlexibilityReservationResponse();

        reservationResponse.setId(reservationId);
        assertEquals(reservationId, reservationResponse.getId());

        OffsetDateTime timestamp = OffsetDateTime.parse("2022-10-24T14:15:22Z");
        reservationResponse.setTimestamp(timestamp);
        assertEquals(timestamp, reservationResponse.getTimestamp());

        UUID assetId = UUID.fromString("9179b887-04ef-4ce5-ab3a-b5bbd39ea3c8");
        reservationResponse.setAssetId(assetId);
        assertEquals(assetId, reservationResponse.getAssetId());
        UUID marketId = UUID.fromString("8a5075bf-2552-4119-b135-61ddcfd37ba2");
        reservationResponse.setMarketId(marketId);
        assertEquals(marketId, reservationResponse.getMarketId());

        UUID positiveBidId = UUID.fromString("8a5075bf-2552-4119-b135-61ddcfd37ba2");
        reservationResponse.setPositiveBidId(positiveBidId);
        assertEquals(positiveBidId, reservationResponse.getPositiveBidId());
        UUID negativeBidId = UUID.fromString("8a5075bf-2552-4119-b135-61ddcfd37ba2");
        reservationResponse.setNegativeBidId(negativeBidId);
        assertEquals(negativeBidId, reservationResponse.getNegativeBidId());

        reservationResponse.setPositiveValue(200.0);
        assertEquals(200.0, reservationResponse.getPositiveValue());

        reservationResponse.setPositiveCapacityPrice(1.5);
        assertEquals(1.5, reservationResponse.getPositiveCapacityPrice());

        reservationResponse.setPositiveEnergyPrice(1.5);
        assertEquals(1.5, reservationResponse.getPositiveEnergyPrice());

        reservationResponse.setNegativeValue(250.0);
        assertEquals(250.0, reservationResponse.getNegativeValue());

        reservationResponse.setNegativeCapacityPrice(2.0);
        assertEquals(2.0, reservationResponse.getNegativeCapacityPrice());

        reservationResponse.setNegativeEnergyPrice(2.0);
        assertEquals(2.0, reservationResponse.getNegativeEnergyPrice());

        OffsetDateTime updatedAt = OffsetDateTime.parse("2022-10-10T11:42:12.794363Z");
        reservationResponse.setUpdatedAt(updatedAt);
        assertEquals(updatedAt, reservationResponse.getUpdatedAt());
    }

    @Test
    void shouldHandleExtremeValues() {
        FlexibilityReservationResponse response = new FlexibilityReservationResponse();
        response.setId(Long.MAX_VALUE);
        response.setPositiveValue(Double.MAX_VALUE);
        response.setNegativeValue(Double.MIN_VALUE);

        assertEquals(Long.class, ((Object)response.getId()).getClass());
        assertEquals(Double.MAX_VALUE, response.getPositiveValue());
        assertEquals(Double.MIN_VALUE, response.getNegativeValue());
    }

    @Test
    void shouldValidateRequiredFields() {
        FlexibilityReservationResponse response = new FlexibilityReservationResponse();
        // Set some fields but leave required ones null
        response.setPositiveValue(200.0);  // Optional

        // Use validator
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<FlexibilityReservationResponse>> violations = validator.validate(response);

        // Should have violations for id, timestamp, assetId, marketId, updatedAt
        assert violations.size() == 5;  // At least the required fields
        
        // Check specific fields
        assert violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id"));
        assert violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("timestamp"));
        assert violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("assetId"));
        assert violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("marketId"));
        assert violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("updatedAt"));
    }
    
}
