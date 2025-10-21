package com.smarthealth.dto.request;

import java.util.Objects;
import java.math.BigDecimal;

/**
 * Vital signs request DTO
 * 
 * @author Smart Health Team
 */
public class VitalSignsRequest {

    private BigDecimal systolicPressure;
    private BigDecimal diastolicPressure;
    private Integer heartRate;
    private BigDecimal temperature;
    private BigDecimal oxygenSaturation;
    private String notes;

    // Default constructor    public VitalSignsRequest() {}
    // Getters and Setters    public BigDecimal getSystolicPressure() {        return systolicPressure;    }    public void setSystolicPressure(BigDecimal systolicPressure) {        this.systolicPressure = systolicPressure;    }    public BigDecimal getDiastolicPressure() {        return diastolicPressure;    }    public void setDiastolicPressure(BigDecimal diastolicPressure) {        this.diastolicPressure = diastolicPressure;    }    public Integer getHeartRate() {        return heartRate;    }    public void setHeartRate(Integer heartRate) {        this.heartRate = heartRate;    }    public BigDecimal getTemperature() {        return temperature;    }    public void setTemperature(BigDecimal temperature) {        this.temperature = temperature;    }    public BigDecimal getOxygenSaturation() {        return oxygenSaturation;    }    public void setOxygenSaturation(BigDecimal oxygenSaturation) {        this.oxygenSaturation = oxygenSaturation;    }    public String getNotes() {        return notes;    }    public void setNotes(String notes) {        this.notes = notes;    }
    // equals, hashCode, and toString methods    @Override    public boolean equals(Object o) {        if (this == o) return true;        if (o == null || getClass() != o.getClass()) return false;        VitalSignsRequest that = (VitalSignsRequest) o;        return java.util.Objects.equals(systolicPressure, that.systolicPressure) &&
               java.util.Objects.equals(diastolicPressure, that.diastolicPressure) &&
               java.util.Objects.equals(heartRate, that.heartRate) &&
               java.util.Objects.equals(temperature, that.temperature) &&
               java.util.Objects.equals(oxygenSaturation, that.oxygenSaturation) &&
               java.util.Objects.equals(notes, that.notes);    }
    @Override    public int hashCode() {        return java.util.Objects.hash(systolicPressure, diastolicPressure, heartRate, temperature, oxygenSaturation, notes);    }
    @Override    public String toString() {        return "VitalSignsRequest{" +                "systolicPressure='" + systolicPressure + "'" + "\n" +                "diastolicPressure='" + diastolicPressure + "'" + "\n" +                "heartRate='" + heartRate + "'" + "\n" +                "temperature='" + temperature + "'" + "\n" +                "oxygenSaturation='" + oxygenSaturation + "'" + "\n" +                "notes='" + notes + "'" +                '}';    }
}