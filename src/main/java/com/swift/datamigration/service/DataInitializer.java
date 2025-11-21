package com.swift.datamigration.service;

import com.swift.datamigration.entity.User;
import com.swift.datamigration.repository.SourceRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer {

    private final SourceRepository sourceRepository;

    @PostConstruct
    public void init() {
        // Create sample data with some problematic records
        List<User> users = Arrays.asList(
                createUser("john_doe", "john@example.com", "John", "Doe", true, "normal data"),
                createUser("jane_smith", "jane@example.com", "Jane", "Smith", true, "special data"),
                createUser("invalid_user", "invalid@example.com", "Invalid", "User", true, "x".repeat(2000)), // This will fail
                createUser("no_email", null, "No", "Email", true, "normal"), // This will fail
                createUser("bob_wilson", "bob@example.com", "Bob", "Wilson", false, null),
                createUser("test_invalid", "test@example.com", "Test", "User", true, "valid data") // Username will cause failure
        );

        sourceRepository.saveAll(users);
        System.out.println("Sample data initialized with " + users.size() + " records");
    }

    private User createUser(String username, String email, String firstName,
                            String lastName, Boolean active, String specialData) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setActive(active);
        user.setSpecialData(specialData);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }
}