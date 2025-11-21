package com.swift.datamigration.repository;


import com.swift.datamigration.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SourceRepository extends JpaRepository<User, Long> {

    @Query("SELECT u FROM User u WHERE u.active = true")
    List<User> findAllActiveUsers();

    @Query(value = "SELECT COUNT(*) FROM users WHERE active = true", nativeQuery = true)
    long countActiveUsers();
}