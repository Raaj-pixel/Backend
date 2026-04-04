package com.stockprediction.controller;

import com.stockprediction.model.Stock;
import com.stockprediction.model.StockRecord;
import com.stockprediction.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    @Autowired
    private StockService stockService;

    @GetMapping
    public ResponseEntity<List<Stock>> getAllStocks() {
        return ResponseEntity.ok(stockService.getAllStocks());
    }

    @GetMapping("/{name}/history")
    public ResponseEntity<Stock> getStockHistory(@PathVariable String name) {
        return stockService.getStockHistory(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{name}/history")
    public ResponseEntity<Stock> addStockRecord(@PathVariable String name, @RequestBody StockRecord record) {
        try {
            return ResponseEntity.ok(stockService.saveRecord(name, record));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
