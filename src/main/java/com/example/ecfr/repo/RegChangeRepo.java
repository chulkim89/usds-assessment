package com.example.ecfr.repo;

import com.example.ecfr.model.Agency;
import com.example.ecfr.model.RegChange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface RegChangeRepo extends JpaRepository<RegChange, Long> {
    long countByAgencyAndChangeTypeAndPublishDate(Agency agency, RegChange.ChangeType changeType, LocalDate publishDate);
}
