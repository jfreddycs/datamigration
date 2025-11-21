package com.swift.datamigration.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MigrationResult {
    private long totalProcessed;
    private long successfulMigrations;
    private long failedMigrations;
    private List<MigrationError> errors = new ArrayList<>();
    private long durationMs;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MigrationError {
        private Long recordId;
        private String errorMessage;
        private String recordData;

        public MigrationError(Long recordId, String errorMessage) {
            this.recordId = recordId;
            this.errorMessage = errorMessage;
        }
    }

    public void addError(Long recordId, String errorMessage, String recordData) {
        this.errors.add(new MigrationError(recordId, errorMessage, recordData));
        this.failedMigrations++;
    }

    public void incrementSuccess() {
        this.successfulMigrations++;
    }
}
