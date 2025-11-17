package com.invt.reservation.csv.api.service;

import java.io.IOException;
import java.io.StringWriter;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.invt.reservation.csv.api.entity.FlexibilityReservation;
import com.invt.reservation.csv.api.exception.CsvGenerationException;
import com.opencsv.CSVWriter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CsvService {

    private record GroupKey(OffsetDateTime timestamp, UUID assetId, UUID marketId) {}

    /**
     * Generates a CSV report of flexibility reservations asynchronously.
     *
     * This method is designed for high performance and memory efficiency by processing
     * data in pages rather than loading the entire dataset into memory. It uses a
     * functional approach, accepting a `pageFetcher` to retrieve data incrementally.
     *
     * Two modes are supported:
     * 1.  **Detail Mode (`total = false`):** Streams records directly from the database
     *     to the CSV writer page by page. This has a minimal memory footprint and can
     *     scale to extremely large datasets.
     * 2.  **Aggregate Mode (`total = true`):** Performs an efficient in-memory streaming
     *     aggregation. It processes records page by page, updating an aggregation map
     *     incrementally. This avoids loading all records into a list, making it far
     *     more scalable than a naive `collect` operation, though memory usage will
     *     grow with the cardinality of the group keys (timestamp, assetId, marketId).
     *
     * @param pageFetcher A function that accepts a {@link Pageable} and returns a {@link Page} of reservations.
     * @param total If true, aggregates results into hourly totals. If false or null, provides full detail.
     * @return A {@link CompletableFuture} containing the CSV data as a String upon completion.
     * @throws CsvGenerationException if an error occurs during CSV writing.
     */
    @Async
    public CompletableFuture<String> generateCsv(Function<Pageable, Page<FlexibilityReservation>> pageFetcher, Boolean total) {
        StringWriter writer = new StringWriter();
        try (CSVWriter csvWriter = new CSVWriter(writer)) {
            // Header
            String[] header = {"timestamp", "assetId", "marketId", "positiveBidId", "negativeBidId", 
                               "positiveValue", "positiveCapacityPrice", "positiveEnergyPrice", 
                               "negativeValue", "negativeCapacityPrice", "negativeEnergyPrice", "updatedAt"};
            csvWriter.writeNext(header);

            if (total != null && total) {
                // In-memory streaming aggregation. This is more memory-efficient than loading
                // the entire dataset into a list, as it processes data page by page.
                Map<GroupKey, double[]> aggregationMap = new HashMap<>();

                Pageable pageable = PageRequest.of(0, 1000);
                Page<FlexibilityReservation> page;
                do {
                    page = pageFetcher.apply(pageable);
                    for (FlexibilityReservation res : page.getContent()) {
                        GroupKey key = new GroupKey(res.getTimestamp(), res.getAssetId(), res.getMarketId());
                        // Use compute to update the sums for the key. v[0] is sumPositive, v[1] is sumNegative.
                        aggregationMap.compute(key, (k, v) -> {
                            if (v == null) {
                                v = new double[2];
                            }
                            if (res.getPositiveValueMW() != null) {
                                v[0] += res.getPositiveValueMW();
                            }
                            if (res.getNegativeValueMW() != null) {
                                v[1] += res.getNegativeValueMW();
                            }
                            return v;
                        });
                    }
                    pageable = page.nextPageable();
                } while (page.hasNext());
                
                // Sort by timestamp for consistent output and write to CSV
                aggregationMap.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey(Comparator.comparing(GroupKey::timestamp)))
                    .forEach(entry -> {
                        GroupKey key = entry.getKey();
                        double[] values = entry.getValue();
                        
                        csvWriter.writeNext(new String[]{
                            key.timestamp().toString(),
                            key.assetId().toString(),
                            key.marketId().toString(),
                            "", // positiveBidId
                            "", // negativeBidId
                            String.valueOf(values[0]), // sumPositive
                            "", // positiveCapacityPrice
                            "", // positiveEnergyPrice
                            String.valueOf(values[1]), // sumNegative
                            "", // negativeCapacityPrice
                            "", // negativeEnergyPrice
                            ""  // updatedAt
                        });
                    });
            } else {
                // Full detail rows CSV - stream pages
                Pageable pageable = PageRequest.of(0, 1000);
                Page<FlexibilityReservation> page;
                do {
                    page = pageFetcher.apply(pageable);
                    for (FlexibilityReservation res : page.getContent()) {
                        csvWriter.writeNext(res.toCsvRow());
                    }
                    pageable = page.nextPageable();
                } while (page.hasNext());
            }
        } catch (IOException e) { 
            // Log the failure with context (total flag)
            log.error("CSV generation failed (Total flag: {}). Root cause: {}", 
                total, e.getMessage(), e);

            // 2. Wrap and rethrow with custom exception
            String message = String.format("CSV export failed. Check logs for details.");
            throw new CsvGenerationException(message, e);
            
        } 
        return CompletableFuture.completedFuture(writer.toString());
    }
}
