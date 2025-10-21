package com.smarthealth.dto.request;

import com.smarthealth.entity.HealthRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Health record request DTO
 * 
 * @author Smart Health Team
 */
public class HealthRecordRequest {

    private HealthRecord.RecordType recordType;
    private BigDecimal systolicPressure;
    private BigDecimal diastolicPressure;
    private Integer heartRate;
    private BigDecimal temperature;
    private BigDecimal weight;
    private BigDecimal height;
    private BigDecimal bloodSugar;
    private BigDecimal oxygenSaturation;
    private String notes;
    private LocalDateTime recordedAt;

    // Default constructor
    public HealthRecordRequest() {}

    // Constructor with parameters
    public HealthRecordRequest(HealthRecord.RecordType recordType, String notes) {
        this.recordType = recordType;
        this.notes = notes;
    }

    // Getters and Setters
    public HealthRecord.RecordType getRecordType() {
        return recordType;
    }

    public void setRecordType(HealthRecord.RecordType recordType) {
        this.recordType = recordType;
    }

    public BigDecimal getSystolicPressure() {
        return systolicPressure;
    }

    public void setSystolicPressure(BigDecimal systolicPressure) {
        this.systolicPressure = systolicPressure;
    }

    public BigDecimal getDiastolicPressure() {
        return diastolicPressure;
    }

    public void setDiastolicPressure(BigDecimal diastolicPressure) {
        this.diastolicPressure = diastolicPressure;
    }

    public Integer getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(Integer heartRate) {
        this.heartRate = heartRate;
    }

    public BigDecimal getTemperature() {
        return temperature;
    }

    public void setTemperature(BigDecimal temperature) {
        this.temperature = temperature;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getHeight() {
        return height;
    }

    public void setHeight(BigDecimal height) {
        this.height = height;
    }

    public BigDecimal getBloodSugar() {
        return bloodSugar;
    }

    public void setBloodSugar(BigDecimal bloodSugar) {
        this.bloodSugar = bloodSugar;
    }

    public BigDecimal getOxygenSaturation() {
        return oxygenSaturation;
    }

    public void setOxygenSaturation(BigDecimal oxygenSaturation) {
        this.oxygenSaturation = oxygenSaturation;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }

    // equals, hashCode, and toString methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthRecordRequest that = (HealthRecordRequest) o;
        return java.util.Objects.equals(recordType, that.recordType) &&
               java.util.Objects.equals(systolicPressure, that.systolicPressure) &&
               java.util.Objects.equals(diastolicPressure, that.diastolicPressure) &&
               java.util.Objects.equals(heartRate, that.heartRate) &&
               java.util.Objects.equals(temperature, that.temperature) &&
               java.util.Objects.equals(weight, that.weight) &&
               java.util.Objects.equals(height, that.height) &&
               java.util.Objects.equals(bloodSugar, that.bloodSugar) &&
               java.util.Objects.equals(oxygenSaturation, that.oxygenSaturation) &&
               java.util.Objects.equals(notes, that.notes) &&
               java.util.Objects.equals(recordedAt, that.recordedAt);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(recordType, systolicPressure, diastolicPressure, heartRate, temperature, weight, height, bloodSugar, oxygenSaturation, notes, recordedAt);
    }

    @Override
    public String toString() {
        return "HealthRecordRequest{" +
                "recordType=" + recordType +
                ", systolicPressure=" + systolicPressure +
                ", diastolicPressure=" + diastolicPressure +
                ", heartRate=" + heartRate +
                ", temperature=" + temperature +
                ", weight=" + weight +
                ", height=" + height +
                ", bloodSugar=" + bloodSugar +
                ", oxygenSaturation=" + oxygenSaturation +
                ", notes='" + notes + '\'' +
                ", recordedAt=" + recordedAt +
                '}';
    }
}
