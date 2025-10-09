package com.example.erp.service;

import com.example.erp.model.Location;
import com.example.erp.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LocationService {
    private final LocationRepository repo;

    public LocationService(LocationRepository repo) {
        this.repo = repo;
    }

    public List<Location> findAll() { return repo.findAll(); }
    public Optional<Location> findById(Long id) { return repo.findById(id); }
    public Location save(Location l) { return repo.save(l); }
    public void deleteById(Long id) { repo.deleteById(id); }
}