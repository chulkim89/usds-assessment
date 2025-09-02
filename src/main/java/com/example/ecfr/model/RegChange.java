package com.example.ecfr.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class RegChange {
    public enum ChangeType {
        ADDED,
        MODIFIED,
        REMOVED
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private RegSection regSection;

    @ManyToOne(optional = false)
    private Agency agency;

    @Enumerated(EnumType.STRING)
    private ChangeType changeType;

    private LocalDate publishDate;
    private LocalDate effectiveDate;

    public RegChange() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RegSection getRegSection() {
        return regSection;
    }

    public void setRegSection(RegSection regSection) {
        this.regSection = regSection;
    }

    public Agency getAgency() {
        return agency;
    }

    public void setAgency(Agency agency) {
        this.agency = agency;
    }

    public ChangeType getChangeType() {
        return changeType;
    }

    public void setChangeType(ChangeType changeType) {
        this.changeType = changeType;
    }

    public LocalDate getPublishDate() {
        return publishDate;
    }

    public void setPublishDate(LocalDate publishDate) {
        this.publishDate = publishDate;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(LocalDate effectiveDate) {
        this.effectiveDate = effectiveDate;
    }
}