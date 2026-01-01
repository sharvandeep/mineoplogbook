package com.demo.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "EquipmentUsage")
public class EquipmentUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usageId")
    private int usageId;

    @Column(name = "mineId", nullable = false)
    private int mineId;        // ID only

    @Column(name = "equipmentId", nullable = false)
    private int equipmentId;   // ID only

    @Column(name = "usageDate", nullable = false)
    @Temporal(TemporalType.DATE)
    private Date usageDate;

    @Column(name = "runningHours")
    private double runningHours;

    @Column(name = "breakdown")
    private String breakdown;

    @Column(name = "downtimeHours")
    private double downtimeHours;

    // ===== Getters & Setters =====

    public int getUsageId() {
        return usageId;
    }

    public void setUsageId(int usageId) {
        this.usageId = usageId;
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

    public Date getUsageDate() {
        return usageDate;
    }

    public void setUsageDate(Date usageDate) {
        this.usageDate = usageDate;
    }

    public double getRunningHours() {
        return runningHours;
    }

    public void setRunningHours(double runningHours) {
        this.runningHours = runningHours;
    }

    public String getBreakdown() {
        return breakdown;
    }

    public void setBreakdown(String breakdown) {
        this.breakdown = breakdown;
    }

    public double getDowntimeHours() {
        return downtimeHours;
    }

    public void setDowntimeHours(double downtimeHours) {
        this.downtimeHours = downtimeHours;
    }
}
