package com.demo.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "SafetyIncident")
public class SafetyIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "incidentId")
    private int incidentId;

    @Column(name = "mineId", nullable = false)
    private int mineId;          // ID only

    @Column(name = "equipmentId")
    private int equipmentId;     // ID only

    @Column(name = "workerId")
    private int workerId;        // ID only

    @Column(name = "incidentDate", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date incidentDate;

    @Column(name = "type")
    private String type;

    @Column(name = "severity", nullable = false)
    private int severity;

    @Column(name = "cost")
    private double cost;

    @Column(name = "status")
    private String status;

    // ===== Getters & Setters =====

    public int getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(int incidentId) {
        this.incidentId = incidentId;
    }

    public int getMineId() {
        return mineId;
    }

    public void setMineId(int mineId) {
        this.mineId = mineId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getWorkerId() {
        return workerId;
    }

    public void setWorkerId(int workerId) {
        this.workerId = workerId;
    }

    public Date getIncidentDate() {
        return incidentDate;
    }

    public void setIncidentDate(Date incidentDate) {
        this.incidentDate = incidentDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getSeverity() {
        return severity;
    }

    public void setSeverity(int severity) {
        this.severity = severity;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
