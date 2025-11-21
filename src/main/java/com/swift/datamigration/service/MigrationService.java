package com.swift.datamigration.service;


import com.swift.datamigration.dto.MigrationResult;
import com.swift.datamigration.entity.User;
import com.swift.datamigration.repository.SourceRepository;
import com.swift.datamigration.repository.TargetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MigrationService {

    private final SourceRepository sourceRepository;
    private final TargetRepository targetRepository;
    private final DataMigrationExecutor dataMigrationExecutor;

    public MigrationResult migrateAllUsers() {
        log.info("Starting migration of all users");
        List<User> users = sourceRepository.findAll();
        return dataMigrationExecutor.migrateUsers(users, "ALL_USERS");
    }

    public MigrationResult migrateActiveUsers() {
        log.info("Starting migration of active users");
        List<User> users = sourceRepository.findAllActiveUsers();
        return dataMigrationExecutor.migrateUsers(users, "ACTIVE_USERS");
    }

    @Transactional(readOnly = true)
    public long getSourceRecordCount() {
        return sourceRepository.count();
    }

    @Transactional(readOnly = true)
    public long getTargetRecordCount() {
        return targetRepository.count();
    }
}