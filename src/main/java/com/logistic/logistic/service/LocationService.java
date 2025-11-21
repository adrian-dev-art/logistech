package com.logistic.logistic.service;

import com.logistic.logistic.model.Location;
import com.logistic.logistic.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {
    @Autowired
    private LocationRepository repository;

    public List<Location> findAll() {
        return repository.findAll();
    }

    public Location save(Location location) {
        return repository.save(location);
    }

    // Method ini yang sebelumnya hilang
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}