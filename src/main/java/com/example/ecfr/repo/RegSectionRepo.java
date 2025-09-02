package com.example.ecfr.repo;

import com.example.ecfr.model.Agency;
import com.example.ecfr.model.RegSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RegSectionRepo extends JpaRepository<RegSection, Long> {
    Optional<RegSection> findFirstByAgencyAndPartAndSectionOrderByVersionDateDesc(Agency agency, String part, String section);
    List<RegSection> findByAgencyAndVersionDate(Agency agency, LocalDate versionDate);
}
