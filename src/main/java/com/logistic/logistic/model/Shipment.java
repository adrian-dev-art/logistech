package com.logistic.logistic.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Shipment {
    @Id
    private String id;

    // --- CRITICAL FIX ---
    // This must be a Customer object, NOT a String
    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "customer_id")
    private Customer customer;
    // --------------------
    @ManyToOne
    @JoinColumn(name = "fleet_id") // Akan membuat kolom fleet_id di tabel Shipment
    private Fleet fleet;

    private String origin;
    private String destination;
    private String status;
    private String type;
    private String eta;
}