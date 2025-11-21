package com.swift.datamigration.service;

import com.swift.datamigration.dto.MigrationResult;
import com.swift.datamigration.entity.User;
import com.swift.datamigration.repository.TargetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataMigrationExecutor {

    private final TargetRepository targetRepository;

    public MigrationResult migrateUsers(List<User> users, String migrationType) {
        long startTime = System.currentTimeMillis();
        MigrationResult result = new MigrationResult();
        result.setTotalProcessed(users.size());

        log.info("Migrating {} users for migration type: {}", users.size(), migrationType);

        for (User user : users) {
            try {
                migrateUserWithNewTransaction(user);
                result.incrementSuccess();
                log.debug("Successfully migrated user: {}", user.getUsername());
            } catch (Exception e) {
                handleMigrationError(user, e, result);
            }
        }

        long endTime = System.currentTimeMillis();
        result.setDurationMs(endTime - startTime);

        logMigrationResult(result, migrationType);
        return result;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW,
            transactionManager = "targetTransactionManager")
    public void migrateUserWithNewTransaction(User user) {
        // Create a new instance to avoid detached entity issues
        User userToSave = createUserCopy(user);
        userToSave.setCreatedAt(LocalDateTime.now());

        // Simulate potential data issues
        validateUserData(userToSave);

        targetRepository.save(userToSave);
    }

    private User createUserCopy(User original) {
        User copy = new User();
        copy.setUsername(original.getUsername());
        copy.setEmail(original.getEmail());
        copy.setFirstName(original.getFirstName());
        copy.setLastName(original.getLastName());
        copy.setActive(original.getActive());
        copy.setSpecialData(original.getSpecialData());
        return copy;
    }

    private void validateUserData(User user) {
        // Simulate validation that might fail for some records
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }

        if (user.getUsername() != null && user.getUsername().contains("invalid")) {
            throw new IllegalArgumentException("Invalid username pattern detected");
        }

        // Simulate special data validation that might fail
        if (user.getSpecialData() != null && user.getSpecialData().length() > 1000) {
            throw new IllegalArgumentException("Special data too large: " + user.getSpecialData().length());
        }
    }

    private void handleMigrationError(User user, Exception e, MigrationResult result) {
        String errorMessage = String.format("Failed to migrate user %s: %s",
                user.getUsername(), e.getMessage());

        log.warn("Migration error for user {}: {}", user.getId(), e.getMessage());

        result.addError(
                user.getId(),
                errorMessage,
                String.format("User{username=%s, email=%s}", user.getUsername(), user.getEmail())
        );
    }

    private void logMigrationResult(MigrationResult result, String migrationType) {
        log.info("=== Migration Result [{}] ===", migrationType);
        log.info("Total processed: {}", result.getTotalProcessed());
        log.info("Successful: {}", result.getSuccessfulMigrations());
        log.info("Failed: {}", result.getFailedMigrations());
        log.info("Duration: {} ms", result.getDurationMs());
        log.info("Success rate: {:.2f}%",
                (double) result.getSuccessfulMigrations() / result.getTotalProcessed() * 100);

        if (!result.getErrors().isEmpty()) {
            log.warn("Errors encountered:");
            result.getErrors().forEach(error ->
                    log.warn("  Record {}: {}", error.getRecordId(), error.getErrorMessage()));
        }
    }
}