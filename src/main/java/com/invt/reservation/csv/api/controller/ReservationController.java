package com.invt.reservation.csv.api.controller;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.exception.CsvGenerationException;
import com.invt.reservation.csv.api.model.FlexibilityReservationResponse;
import com.invt.reservation.csv.api.service.CsvService;
import com.invt.reservation.csv.api.service.ReservationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.PastOrPresent;


@RestController
@RequestMapping("/api/v1/flexibility/reservations")
@Tag(name = "Flexibility Reservations", description = "APIs for managing flexibility reservation data")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private CsvService csvService;

    @GetMapping(value = "/{assetId}/market/{marketId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get reservations as JSON", 
               description = "Retrieves a list of flexibility reservations for the specified asset and market in JSON format. " +
                             "Example: Use assetId '550e8400-e29b-41d4-a716-446655440000' and marketId '660e8400-e29b-41d4-a716-446655440000'")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved reservations"),
        @ApiResponse(responseCode = "204", description = "No reservations found for the given asset and market")
    })
    public ResponseEntity<List<FlexibilityReservationResponse>> getReservations(
        @Parameter(description = "Unique identifier of the asset", example = "550e8400-e29b-41d4-a716-446655440000") @PathVariable UUID assetId, 
        @Parameter(description = "Unique identifier of the market", example = "660e8400-e29b-41d4-a716-446655440000") @PathVariable UUID marketId) {

        List<FlexibilityReservationResponse> reservations = reservationService.getReservations(assetId, marketId);
        
        if (reservations.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(reservations);
    }

    @GetMapping(value = "/{assetId}/market/{marketId}/export", produces = "text/csv; charset=UTF-8")
    @Operation(summary = "Export reservations as CSV", 
               description = "Exports flexibility reservations for the specified asset and market as a CSV file. " +
                             "Supports optional date filtering and aggregation. " +
                             "Example: Use assetId '550e8400-e29b-41d4-a716-446655440000', marketId '660e8400-e29b-41d4-a716-446655440000', " +
                             "from '2022-10-24T00:00:00Z', to '2022-10-25T23:59:59Z', type=true")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully exported CSV file"),
        @ApiResponse(responseCode = "204", description = "No reservations found for the given criteria"),
        @ApiResponse(responseCode = "400", description = "Invalid date parameters")
    })
    public ResponseEntity<String> getReservationCSV(
        @Parameter(description = "Unique identifier of the asset", example = "550e8400-e29b-41d4-a716-446655440000") @PathVariable UUID assetId, 
        @Parameter(description = "Unique identifier of the market", example = "660e8400-e29b-41d4-a716-446655440000") @PathVariable UUID marketId,
        @Parameter(description = "Start date for filtering reservations (ISO date-time format)", example = "2022-10-24T00:00:00Z") 
        @RequestParam(required = false) 
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
        @PastOrPresent(message = "From date cannot be in the future") OffsetDateTime from,
        @Parameter(description = "End date for filtering reservations (ISO date-time format)", example = "2022-10-25T23:59:59Z") 
        @RequestParam(required = false) 
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
        OffsetDateTime to,
        @Parameter(description = "Whether to aggregate reservations by total values", example = "true") 
        @RequestParam(name = "type", required = false) Boolean aggregateByTotal) {
            
            if (from != null && to != null && from.isAfter(to)) {
                throw new IllegalArgumentException("'from' date cannot be after the 'to' date.");
            }
            
            // Check if there are any reservations by fetching the first page
            Pageable firstPage = PageRequest.of(0, 1);
            Page<FlexibilityReservation> checkPage = reservationService.getReservationsPage(assetId, marketId, from, to, firstPage);
            if (checkPage.isEmpty()) {
                // Return 204 No Content, ensuring no file is downloaded.
                return ResponseEntity.noContent().build(); 
            }

            String csv;
            try {
                csv = csvService.generateCsv(pageable -> reservationService.getReservationsPage(assetId, marketId, from, to, pageable), aggregateByTotal).get();
            } catch (Exception e) {
                throw new CsvGenerationException("Failed to generate CSV", e);
            }
            
            return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=flexibility-reservations.csv")
                .body(csv);
    }
    
}