package com.example.demo.repository;

import com.example.demo.entity.DocumentUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentUsageRepository extends JpaRepository<DocumentUsageRecord, String> {
}
