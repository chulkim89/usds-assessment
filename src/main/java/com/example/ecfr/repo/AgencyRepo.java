package com.example.ecfr.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.ecfr.model.Agency;
import java.util.Optional;
public interface AgencyRepo extends JpaRepository<Agency, Long> {
    Optional<Agency> findByName(String name);
}
