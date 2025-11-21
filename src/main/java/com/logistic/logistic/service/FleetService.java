package com.logistic.logistic.service;

import com.logistic.logistic.model.Fleet;
import com.logistic.logistic.repository.FleetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FleetService {
    @Autowired
    private FleetRepository repository;

    public List<Fleet> findAll() {
        return repository.findAll();
    }

    public Fleet save(Fleet fleet) {
        return repository.save(fleet);
    }

    public void deleteById(String id) {
        repository.deleteById(id);
    }
}