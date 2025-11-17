package com.invt.reservation.csv.api.service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;

@SpringBootTest
public class CsvServiceTest {

    private static final String CSV_HEADER = "\"timestamp\",\"assetId\",\"marketId\"," +
        "\"positiveBidId\",\"negativeBidId\",\"positiveValue\",\"positiveCapacityPrice\"," +
        "\"positiveEnergyPrice\",\"negativeValue\",\"negativeCapacityPrice\"," +
        "\"negativeEnergyPrice\",\"updatedAt\"";

    // Timestamps
    private static final String TS_1 = "2022-10-24T14:15:22Z";
    private static final String TS_2 = "2022-10-25T14:15:22Z";

    // Asset IDs
    private static final String ASSET_1 = "9179b887-04ef-4ce5-ab3a-b5bbd39ea3c8";
    private static final String ASSET_2 = "9179b887-04ef-4ce5-ab3a-b5bbd39ea3c9";

    // Market IDs
    private static final String MARKET_1 = "8a5075bf-2552-4119-b135-61ddcfd37ba2";
    private static final String MARKET_2 = "8a5075bf-2552-4119-b135-61ddcfd37ba3";


    @Autowired
    private CsvService csvService;

    /**
     * Factory method to create a FlexibilityReservation with common defaults.
     */
    private FlexibilityReservation createReservation(Long id, String timestamp, String assetId, 
                                                     String marketId, double positive, double negative) {
        FlexibilityReservation r = new FlexibilityReservation();
        r.setId(id);
        r.setTimestamp(OffsetDateTime.parse(timestamp));
        r.setAssetId(UUID.fromString(assetId));
        r.setMarketId(UUID.fromString(marketId));
        r.setPositiveBidId(UUID.randomUUID());
        r.setNegativeBidId(UUID.randomUUID());
        r.setPositiveValue(positive);
        r.setPositiveCapacityPrice(1.5);
        r.setPositiveEnergyPrice(2.5);
        r.setNegativeValue(negative);
        r.setNegativeCapacityPrice(2.0);
        r.setNegativeEnergyPrice(3.0);
        r.setUpdatedAt(OffsetDateTime.now());

        return r;
    }

    private void assertCsvHeader(String csv) {
        assertTrue(csv.contains(CSV_HEADER), "CSV should contain the correct header");
    }

    @Test
    void shouldGenerateCsvWithHeaderAndRow() {
        var r = createReservation(1L, "2025-11-14T19:34:04Z", 
                                  ASSET_1, MARKET_1, 100000.0, -50000.0);

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r), pageable, 1), false).join();

        assertCsvHeader(csv);
        assertEquals(2, csv.lines().count());
        assertTrue(csv.contains("\"2025-11-14T19:34:04Z\""));
    }

    @Test
    void shouldGenerateMultipleRowsForTotalFalse() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_2, ASSET_1, MARKET_1, 200000.0, -100000.0);

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2), pageable, 2), false).join();

        assertCsvHeader(csv);
        assertEquals(3, csv.lines().count());
        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"" + TS_2 + "\""));
    }

    @Test
    void shouldReturnTotalHeaderOnlyForEmptyList() {
        String csvTotalFalse = csvService.generateCsv(pageable -> new PageImpl<>(List.of(), pageable, 0), false).join();

        assertCsvHeader(csvTotalFalse);
        assertEquals(1, csvTotalFalse.lines().count());

        String csvTotalTrue = csvService.generateCsv(pageable -> new PageImpl<>(List.of(), pageable, 0), true).join();

        assertCsvHeader(csvTotalTrue);
        assertEquals(1, csvTotalTrue.lines().count());
    }

    @Test
    void shouldGenerateTotalRowWithEmptyPlaceholders() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_1, ASSET_1, MARKET_1, 100000.0, -200000.0);
        
        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2), pageable, 2), true).join();

        assertCsvHeader(csv); 
    
        assertTrue(csv.contains("\"200.0\""));
        assertTrue(csv.contains("\"-250.0\""));

        // Critical check: all other 7 fields should be blank
        // "marketId","posBidId","negBidId","posValue"
        String expectedRowSegment1 = "\"" + MARKET_1 + "\",\"\",\"\",\"200.0\"";
        
        // "posValue","posCapPrice","posEnPrice","negValue","negCapPrice","negEnPrice","updatedAt"
        String expectedRowSegment2 = "\"200.0\",\"\",\"\",\"-250.0\",\"\",\"\",\"\"";

        assertTrue(csv.contains(expectedRowSegment1), "Bid IDs should be empty");
        assertTrue(csv.contains(expectedRowSegment2), "Prices and updatedAt should be empty");
    }

    @Test
    void shouldGenerateCsvWithTotalRow() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_1, ASSET_1, MARKET_1, 100000.0, -200000.0);

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2), pageable, 2), true).join();

        // All reservations have same timestamp/asset/market, so only one total row (Header + 1 total)
        assertEquals(2, csv.lines().count());
        assertCsvHeader(csv);
        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"200.0\""));  // Total positive
        assertTrue(csv.contains("\"-250.0\"")); // Total negative
    }

    @Test
    void shouldGenerateCsvWithTotalRowMultipleTimestamps() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_1, ASSET_1, MARKET_1, 100000.0, -200000.0); // Total: 200.0, -250.0
        var r3 = createReservation(3L, TS_2, ASSET_2, MARKET_2, 300000.0, -100000.0);
        var r4 = createReservation(4L, TS_2, ASSET_2, MARKET_2, 400000.0, -150000.0); // Total: 700.0, -250.0

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2, r3, r4), pageable, 4), true).join();

        // Each reservation should have its own total row since different timestamps
        assertEquals(3, csv.lines().count());
        assertCsvHeader(csv);

        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"200.0\""));
        assertTrue(csv.contains("\"-250.0\""));

        assertTrue(csv.contains("\"" + TS_2 + "\""));
        assertTrue(csv.contains("\"700.0\""));
        assertTrue(csv.contains("\"-250.0\""));
    }

    @Test
    void shouldGenerateCsvWithTotalRowMultipleAssets() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_1, ASSET_2, MARKET_1, 200000.0, -100000.0);

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2), pageable, 2), true).join();

        // Each reservation should be its own total since different assets
        assertEquals(3, csv.lines().count());
        assertCsvHeader(csv);

        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"100.0\""));
        assertTrue(csv.contains("\"-50.0\""));

        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"200.0\""));
        assertTrue(csv.contains("\"-100.0\""));
    }

    @Test
    void shouldGenerateCsvWithTotalRowMultipleMarkets() {
        var r1 = createReservation(1L, TS_1, ASSET_1, MARKET_1, 100000.0, -50000.0);
        var r2 = createReservation(2L, TS_1, ASSET_1, MARKET_2, 200000.0, -100000.0);

        String csv = csvService.generateCsv(pageable -> new PageImpl<>(List.of(r1, r2), pageable, 2), true).join();

        // Each reservation should be its own row since different markets
        assertEquals(3, csv.lines().count());
        assertCsvHeader(csv);

        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"100.0\""));
        assertTrue(csv.contains("\"-50.0\""));

        assertTrue(csv.contains("\"" + TS_1 + "\""));
        assertTrue(csv.contains("\"200.0\""));
        assertTrue(csv.contains("\"-100.0\""));
    }
}