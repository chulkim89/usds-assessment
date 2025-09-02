package com.example.ecfr.controller;

import com.example.ecfr.model.MetricSnapshot;
import com.example.ecfr.repo.MetricSnapshotRepo;
import com.example.ecfr.service.EcfrService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ApiController {

    private final MetricSnapshotRepo metricSnapshotRepo;
    private final EcfrService ecfrService;

    public ApiController(MetricSnapshotRepo metricSnapshotRepo, EcfrService ecfrService) {
        this.metricSnapshotRepo = metricSnapshotRepo;
        this.ecfrService = ecfrService;
    }

    @GetMapping("/api/metrics")
    public List<MetricSnapshot> getMetrics() {
        return metricSnapshotRepo.findAll();
    }

    @GetMapping("/api/history/{agencyId}")
    public List<MetricSnapshot> getHistory(@PathVariable Long agencyId) {
        return metricSnapshotRepo.findByAgencyIdOrderByCreatedAtAsc(agencyId);
    }

    @PostMapping("/api/ingest")
    public void ingest() {
        ecfrService.ingestTodayMock();
    }

    @PostMapping("/api/ingest/api")
    public void ingestFromApi(@RequestParam String title, @RequestParam String date) throws Exception {
        ecfrService.ingestFromApi(title, date);
    }
}
