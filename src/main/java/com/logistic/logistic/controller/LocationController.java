package com.logistic.logistic.controller;

import com.logistic.logistic.model.Location;
import com.logistic.logistic.service.LocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000") // Izinkan akses dari React
@RestController
@RequestMapping("/api/locations")
public class LocationController {
    @Autowired
    private LocationService service;

    // 1. GET: Ambil semua lokasi (Sudah ada sebelumnya)
    @GetMapping
    public List<Location> getAll() {
        return service.findAll();
    }

    // 2. POST: Simpan lokasi baru (INI YANG KURANG TADI)
    @PostMapping
    public Location create(@RequestBody Location location) {
        return service.save(location);
    }

    // 3. DELETE: Hapus lokasi berdasarkan ID (INI JUGA KURANG)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteById(id);
    }
}