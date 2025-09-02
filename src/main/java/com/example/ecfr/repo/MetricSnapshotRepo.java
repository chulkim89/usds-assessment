package com.example.ecfr.repo;

import com.example.ecfr.model.MetricSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetricSnapshotRepo extends JpaRepository<MetricSnapshot, Long> {
    List<MetricSnapshot> findByAgencyIdOrderByCreatedAtAsc(Long agencyId);
}