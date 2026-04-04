package com.stockprediction.controller;

import com.stockprediction.model.Prediction;
import com.stockprediction.service.PredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @PostMapping("/{name}/predict")
    public ResponseEntity<Prediction> predictNextPrice(@PathVariable String name) {
        try {
            return ResponseEntity.ok(predictionService.predictNextPrice(name));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{name}/prediction")
    public ResponseEntity<List<Prediction>> getPredictions(@PathVariable String name) {
        return ResponseEntity.ok(predictionService.getPredictions(name));
    }
}
