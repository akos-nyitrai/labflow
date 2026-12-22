package com.akosnyitrai.labflow.model;

public class SampleType {
    private final Long id;
    private String name;
    private boolean batchNumberRequired;
    private boolean active;

    public SampleType(Long id, String name, boolean batchNumberRequired) {
        this.id = id;
        this.name = name;
        this.batchNumberRequired  = batchNumberRequired;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isBatchNumberRequired() {
        return batchNumberRequired;
    }

    public boolean isActive() {
        return active;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBatchNumberRequired(boolean batchNumberRequired) {
        this.batchNumberRequired = batchNumberRequired;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
