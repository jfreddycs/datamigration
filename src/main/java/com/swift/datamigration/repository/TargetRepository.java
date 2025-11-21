package com.swift.datamigration.repository;


import com.swift.datamigration.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TargetRepository extends JpaRepository<User, Long> {
}