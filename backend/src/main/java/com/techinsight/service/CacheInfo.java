package com.techinsight.service;

/**
 * Cache Info DTO
 *
 * @author TechInsight Team
 */
public class CacheInfo {
    private String usedMemory;
    private String peakMemory;

    public String getUsedMemory() {
        return usedMemory;
    }

    public void setUsedMemory(String usedMemory) {
        this.usedMemory = usedMemory;
    }

    public String getPeakMemory() {
        return peakMemory;
    }

    public void setPeakMemory(String peakMemory) {
        this.peakMemory = peakMemory;
    }
}
