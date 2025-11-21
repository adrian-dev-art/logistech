package com.logistic.logistic.controller;

import com.logistic.logistic.model.Fleet;
import com.logistic.logistic.service.FleetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/fleet")
public class FleetController {
    @Autowired
    private FleetService service;

    @GetMapping
    public List<Fleet> getAll() {
        return service.findAll();
    }

    @PostMapping
    public Fleet create(@RequestBody Fleet fleet) {
        return service.save(fleet);
    }

    // NEW: Update vehicle status or details
    @PutMapping("/{id}")
    public Fleet update(@PathVariable String id, @RequestBody Fleet fleet) {
        fleet.setId(id);
        return service.save(fleet);
    }

    // NEW: Remove vehicle
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        service.deleteById(id);
    }
}