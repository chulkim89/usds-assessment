package com.example.ecfr.service;

import com.example.ecfr.model.*;
import com.example.ecfr.repo.*;
import com.example.ecfr.util.TextUtils;
import com.example.ecfr.util.XmlParser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EcfrService {

    private final AgencyRepo agencyRepo;
    private final RegSectionRepo regSectionRepo;
    private final RegChangeRepo regChangeRepo;
    private final MetricSnapshotRepo metricSnapshotRepo;
    private final XmlParser xmlParser;

    public EcfrService(AgencyRepo ar, RegSectionRepo rsr, RegChangeRepo rcr, MetricSnapshotRepo msr, XmlParser xmlParser) {
        this.agencyRepo = ar;
        this.regSectionRepo = rsr;
        this.regChangeRepo = rcr;
        this.metricSnapshotRepo = msr;
        this.xmlParser = xmlParser;
    }

    @Transactional
    public void ingestFromApi(String title, String date) throws Exception {
        String urlString = String.format("https://www.ecfr.gov/api/versioner/v1/full/%s/title-%s.xml", date, title);
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        InputStream inputStream = connection.getInputStream();

        List<RegSection> sections = xmlParser.parse(inputStream);

        // The agency is not available in the XML, so we need to get it from the title.
        // This is a simplification, as a title can have multiple agencies.
        // For now, we will just use the title as the agency name.
        String agencyName = "Title " + title;
        Agency agency = agencyRepo.findByName(agencyName).orElseGet(() -> agencyRepo.save(new Agency(agencyName)));

        ingest(agency, sections, LocalDate.parse(date));
    }

    @Transactional
    public void ingestTodayMock() {
        // This method is now a mock entry point to the new ingest logic
        LocalDate today = LocalDate.now();

        String agencyName = "FBI";
        Agency agency = agencyRepo.findByName(agencyName).orElseGet(() -> agencyRepo.save(new Agency(agencyName)));

        // Mock a RegSection
        RegSection section = new RegSection();
        section.setAgency(agency);
        section.setPart("1");
        section.setSection("1");
        section.setVersionDate(today);
        section.setText("This is a test regulation text.");

        ingest(agency, List.of(section), today);
    }

    @Transactional
    public void ingest(Agency agency, List<RegSection> sections, LocalDate versionDate) {
        for (RegSection section : sections) {
            String normalizedText = TextUtils.normalize(section.getText());
            String checksum = TextUtils.sha256(normalizedText);

            Optional<RegSection> existingSection = regSectionRepo.findFirstByAgencyAndPartAndSectionOrderByVersionDateDesc(agency, section.getPart(), section.getSection());

            RegChange.ChangeType changeType;
            if (existingSection.isEmpty()) {
                changeType = RegChange.ChangeType.ADDED;
            } else if (!existingSection.get().getChecksum().equals(checksum)) {
                changeType = RegChange.ChangeType.MODIFIED;
            } else {
                // No change
                continue;
            }

            section.setAgency(agency);
            section.setChecksum(checksum);
            section.setVersionDate(versionDate);
            regSectionRepo.save(section);

            RegChange regChange = new RegChange();
            regChange.setRegSection(section);
            regChange.setAgency(agency);
            regChange.setChangeType(changeType);
            regChange.setPublishDate(versionDate); // Assuming publish date is version date
            regChange.setEffectiveDate(versionDate); // Assuming effective date is version date
            regChangeRepo.save(regChange);
        }

        // Logic for REMOVED changes
        List<RegSection> previousSections = regSectionRepo.findByAgencyAndVersionDate(agency, versionDate.minusDays(1)); // Assuming daily snapshots
        List<RegSection> currentSections = sections;

        for (RegSection prevSection : previousSections) {
            boolean found = false;
            for (RegSection currentSection : currentSections) {
                if (prevSection.getPart().equals(currentSection.getPart()) && prevSection.getSection().equals(currentSection.getSection())) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                RegChange regChange = new RegChange();
                regChange.setRegSection(prevSection);
                regChange.setAgency(agency);
                regChange.setChangeType(RegChange.ChangeType.REMOVED);
                regChange.setPublishDate(versionDate);
                regChange.setEffectiveDate(versionDate);
                regChangeRepo.save(regChange);
            }
        }

        // Compute and store MetricSnapshot
        long addedCount = regChangeRepo.countByAgencyAndChangeTypeAndPublishDate(agency, RegChange.ChangeType.ADDED, versionDate);
        long modifiedCount = regChangeRepo.countByAgencyAndChangeTypeAndPublishDate(agency, RegChange.ChangeType.MODIFIED, versionDate);
        long removedCount = regChangeRepo.countByAgencyAndChangeTypeAndPublishDate(agency, RegChange.ChangeType.REMOVED, versionDate);

        StringBuilder allText = new StringBuilder();
        for (RegSection section : sections) {
            allText.append(section.getText());
            allText.append(" ");
        }
        String combinedText = allText.toString();

        MetricSnapshot snapshot = new MetricSnapshot();
        snapshot.setAgency(agency);
        snapshot.setWordCount((int) TextUtils.wordCount(combinedText));
        snapshot.setChecksumSha256(TextUtils.sha256(combinedText));
        snapshot.setReadability((float) TextUtils.fleschKincaidApprox(combinedText));
        snapshot.setChurn((int) (addedCount + modifiedCount + removedCount));
        snapshot.setAddedCount((int) addedCount);
        snapshot.setModifiedCount((int) modifiedCount);
        snapshot.setRemovedCount((int) removedCount);
        snapshot.setCreatedAt(LocalDateTime.now());
        metricSnapshotRepo.save(snapshot);
    }
}
