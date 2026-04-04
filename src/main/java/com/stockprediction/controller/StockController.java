package com.stockprediction.controller;

import com.stockprediction.model.Stock;
import com.stockprediction.model.StockRecord;
import com.stockprediction.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private static final Logger logger = LoggerFactory.getLogger(StockController.class);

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

    @PostMapping
    public ResponseEntity<Stock> addStockData(@RequestBody Stock stock) {
        logger.info("Received POST request to /api/stocks to add new stock: {}", stock != null ? stock.getName() : "null");
        try {
            Stock saved = stockService.saveStock(stock);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            logger.error("Error saving new stock from API endpoint", e);
            return ResponseEntity.badRequest().build();
        }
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
