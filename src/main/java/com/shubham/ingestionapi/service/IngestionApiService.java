package com.shubham.ingestionapi.service;

import com.shubham.ingestionapi.exception.FileProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j

public class IngestionApiService {

    @Async("ingestionExecutor")
    public void processFile(MultipartFile file) {

        log.info("Started processing in thread: {}", Thread.currentThread().getName());




        long startTime = System.currentTimeMillis();

        int totalRows = 0;
        int successRows = 0;
        int failedRows = 0;

        log.info("Starting ingestion for file: {}", file.getOriginalFilename());

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            // 1. Validate Header
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalArgumentException("CSV file is empty");
            }

            // Normalize header: trim spaces and convert to lowercase
            String normalizedHeader = header.trim().toLowerCase().replaceAll("\\s+", "");
            String expectedHeader = "id,name,email,age";

            if (!normalizedHeader.equals(expectedHeader)) {
                throw new IllegalArgumentException("Invalid CSV header format. Expected: 'id,name,email,age', Got: '" + header + "'");
            }

            String line;
            int rowNumber = 1; // Header is row 1

            // 2. Process each row
            while ((line = reader.readLine()) != null) {

                rowNumber++;
                totalRows++;

                try {
                    String[] columns = line.split(",");

                    if (columns.length != 4) {
                        throw new IllegalArgumentException("Invalid column count");
                    }

                    long id = Long.parseLong(columns[0].trim());
                    String name = columns[1].trim();
                    String email = columns[2].trim();
                    int age = Integer.parseInt(columns[3].trim());

                    // 3. Basic validations
                    if (id <= 0) {
                        throw new IllegalArgumentException("Invalid ID");
                    }

                    if (name.isBlank()) {
                        throw new IllegalArgumentException("Name cannot be empty");
                    }

                    if (!email.contains("@")) {
                        throw new IllegalArgumentException("Invalid email format");
                    }

                    if (age < 18) {
                        throw new IllegalArgumentException("Age must be >= 18");
                    }

                    // 4. If valid → count success
                    successRows++;

                } catch (Exception e) {
                    failedRows++;
                    log.warn("Row {} failed: {} | Data: {}", rowNumber, e.getMessage(), line);
                }
            }

        } catch (Exception e) {
            log.error("File processing failed: {}", e.getMessage(), e);
            throw new FileProcessingException("Failed to process file: " + e.getMessage(), e);
        }

        long endTime = System.currentTimeMillis();

        // 5. Ingestion Summary Logging
        log.info("Ingestion completed for file: {}", file.getOriginalFilename());
        log.info("Total Rows: {}", totalRows);
        log.info("Successful Rows: {}", successRows);
        log.info("Failed Rows: {}", failedRows);
        log.info("Processing Time: {} ms", (endTime - startTime));
    }
}
