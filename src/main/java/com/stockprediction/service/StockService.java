package com.stockprediction.service;

import com.stockprediction.model.Stock;
import com.stockprediction.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.stockprediction.model.StockRecord;
import java.util.List;
import java.util.Optional;

@Service
public class StockService {

    private static final Logger logger = LoggerFactory.getLogger(StockService.class);

    @Autowired
    private StockRepository stockRepository;

    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }

    public Optional<Stock> getStockHistory(String stockName) {
        return stockRepository.findByName(stockName);
    }

    @Transactional
    public Stock saveRecord(String stockName, StockRecord record) {
        Optional<Stock> stockOpt = stockRepository.findByName(stockName);
        if (stockOpt.isEmpty()) {
            throw new RuntimeException("Stock not found: " + stockName);
        }
        Stock stock = stockOpt.get();
        record.setStock(stock);
        stock.getRecords().add(record);
        stockRepository.save(stock);
        
        logger.info("Successfully added new stock record for stock: {} on date: {}", stock.getName(), record.getDate());
        return stock;
    }

    @Transactional
    public Stock saveStock(Stock stock) {
        logger.info("Saving new stock into NeonDB: {}", stock.getName());
        
        // Map the owner side of bidirectional associations for any incoming linked records
        if (stock.getRecords() != null) {
            stock.getRecords().forEach(record -> record.setStock(stock));
        }
        if (stock.getPredictions() != null) {
            stock.getPredictions().forEach(prediction -> prediction.setStock(stock));
        }

        try {
            Stock savedStock = stockRepository.save(stock);
            logger.info("Successfully persisted stock {} with id {} to NeonDB", savedStock.getName(), savedStock.getId());
            return savedStock;
        } catch (Exception e) {
            logger.error("Failed to save stock {} to NeonDB", stock.getName(), e);
            throw new RuntimeException("Database save failed", e);
        }
    }
}
