package com.logistic.logistic.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fleet {
    @Id
    private String id; // e.g., "V-101"

    private String plateNumber;
    private String driverName;
    private String type; // Truck, Van, Drone
    private String status; // Available, On Route, Maintenance
    private Integer fuelLevel;
    private String currentLocation;
}