package com.example.erp.controller;

import com.example.erp.model.Feature;
import com.example.erp.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/features")
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:5173"})
public class FeatureController {

    @Autowired
    private FeatureRepository featureRepository;

    @GetMapping
    public List<Feature> getAllFeatures() {
        return featureRepository.findAll();
    }

    @PostMapping
    public Feature createFeature(@RequestBody Feature feature) {
        return featureRepository.save(feature);
    }

    @PostMapping("/bulk")
    public List<Feature> bulkCreate(@RequestBody List<Feature> features) {
        return featureRepository.saveAll(features);
    }

    @PutMapping("/{id}")
    public Feature updateFeature(@PathVariable Long id, @RequestBody Feature feature) {
        feature.setId(id);
        return featureRepository.save(feature);
    }

    @DeleteMapping("/{id}")
    public void deleteFeature(@PathVariable Long id) {
        featureRepository.deleteById(id);
    }
}