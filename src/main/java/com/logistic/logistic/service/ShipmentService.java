package com.logistic.logistic.service;

import com.logistic.logistic.model.Customer;
import com.logistic.logistic.model.Fleet;
import com.logistic.logistic.model.Shipment;
import com.logistic.logistic.repository.CustomerRepository;
import com.logistic.logistic.repository.FleetRepository;
import com.logistic.logistic.repository.ShipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final FleetRepository fleetRepository;

    @Autowired
    public ShipmentService(ShipmentRepository shipmentRepository, CustomerRepository customerRepository, FleetRepository fleetRepository) {
        this.shipmentRepository = shipmentRepository;
        this.customerRepository = customerRepository;
        this.fleetRepository = fleetRepository;
    }

    public List<Shipment> findAll() {
        return shipmentRepository.findAll();
    }

    public Optional<Shipment> findById(String id) {
        return shipmentRepository.findById(id);
    }

    public Shipment save(Shipment shipment) {
        // 1. Logika Pelanggan
        if (shipment.getCustomer() != null && shipment.getCustomer().getName() != null) {
            Customer existing = customerRepository.findByName(shipment.getCustomer().getName());
            if (existing != null) {
                shipment.setCustomer(existing);
            }
        }

        // 2. Logika Armada (Hanya mencari objek Fleet dari ID yang dikirim)
        if (shipment.getFleet() != null && shipment.getFleet().getId() != null) {
            Fleet existingFleet = fleetRepository.findById(shipment.getFleet().getId()).orElse(null);
            if (existingFleet != null) {
                shipment.setFleet(existingFleet);
            }
        }

        Shipment savedShipment = shipmentRepository.save(shipment);

        // 3. LOGIKA UTAMA: Update status Fleet setelah Shipment disimpan
        updateFleetStatus(savedShipment);

        return savedShipment;
    }

    public void deleteById(String id) {
        // Logika Hapus: Cek apakah armada perlu dikembalikan statusnya
        Optional<Shipment> optionalShipment = shipmentRepository.findById(id);
        if (optionalShipment.isPresent()) {
            Shipment shipment = optionalShipment.get();
            shipmentRepository.deleteById(id);

            // Setelah pengiriman dihapus, cek apakah armadanya bisa dikembalikan ke 'Available'
            if (shipment.getFleet() != null) {
                setFleetAvailable(shipment.getFleet().getId());
            }
        }
    }

    public Shipment updateStatus(String id, String newStatus) {
        return shipmentRepository.findById(id)
                .map(shipment -> {
                    shipment.setStatus(newStatus);
                    Shipment updatedShipment = shipmentRepository.save(shipment);

                    // Panggil update status Fleet
                    updateFleetStatus(updatedShipment);

                    return updatedShipment;
                })
                .orElse(null);
    }

    // --- FUNGSI BARU UNTUK LOGIKA STATUS ARMADA ---

    private void updateFleetStatus(Shipment shipment) {
        if (shipment.getFleet() == null) return; // Jika tidak ada armada, abaikan

        String fleetId = shipment.getFleet().getId();
        Optional<Fleet> optionalFleet = fleetRepository.findById(fleetId);

        if (optionalFleet.isPresent()) {
            Fleet fleet = optionalFleet.get();
            String currentShipmentStatus = shipment.getStatus();

            // KONDISI 1: Pengiriman AKTIF (In Transit)
            if ("In Transit".equals(currentShipmentStatus)) {
                // Ubah status armada menjadi 'On Route' jika belum
                if (!"On Route".equals(fleet.getStatus())) {
                    fleet.setStatus("On Route");
                    fleetRepository.save(fleet);
                }
            }

            // KONDISI 2: Pengiriman SELESAI (Delivered/Cancelled)
            else if ("Delivered".equals(currentShipmentStatus) || "Cancelled".equals(currentShipmentStatus)) {
                // Kembalikan status armada menjadi 'Available'
                setFleetAvailable(fleetId);
            }
            // Catatan: Status 'Pending' diabaikan atau tetap 'Available' (dipegang oleh setFleetAvailable)
        }
    }

    // Helper untuk mengubah status Fleet menjadi Available
    private void setFleetAvailable(String fleetId) {
        Optional<Fleet> optionalFleet = fleetRepository.findById(fleetId);
        if (optionalFleet.isPresent()) {
            Fleet fleet = optionalFleet.get();

            // Hanya kembalikan ke 'Available' jika tidak sedang di-assign ke pengiriman lain
            // (Kita asumsikan satu pengiriman = satu armada untuk kesederhanaan)
            // Cek apakah ada pengiriman lain yang masih 'In Transit' menggunakan fleet ini
            List<Shipment> activeShipments = shipmentRepository.findAll().stream()
                    .filter(s -> s.getFleet() != null && s.getFleet().getId().equals(fleetId) && "In Transit".equals(s.getStatus()))
                    .toList();

            if (activeShipments.isEmpty() || (activeShipments.size() == 1 && activeShipments.get(0).getId().equals(fleetId))) {
                // Jika tidak ada tugas aktif lain, atau tugas aktif itu adalah yang baru saja selesai
                fleet.setStatus("Available");
                fleetRepository.save(fleet);
            }
        }
    }
}