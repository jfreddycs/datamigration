package com.swift.datamigration;

import com.swift.datamigration.dto.MigrationResult;
import com.swift.datamigration.service.MigrationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class DatamigrationApplication implements CommandLineRunner {

    private final MigrationService migrationService;

    public static void main(String[] args) {
        SpringApplication.run(DatamigrationApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("=== Starting Data Migration Demo ===");

        // Show initial counts
        log.info("Source records: {}", migrationService.getSourceRecordCount());
        log.info("Target records: {}", migrationService.getTargetRecordCount());

        // Perform migration
        MigrationResult result = migrationService.migrateAllUsers();

        // Show final counts
        log.info("After migration - Target records: {}", migrationService.getTargetRecordCount());

        log.info("=== Data Migration Demo Completed ===");

        // Keep application running for inspection
        Thread.sleep(5000);
    }
}
